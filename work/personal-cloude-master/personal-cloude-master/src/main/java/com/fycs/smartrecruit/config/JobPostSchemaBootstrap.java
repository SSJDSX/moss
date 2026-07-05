package com.fycs.smartrecruit.config;

import cn.hutool.core.util.StrUtil;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Component;

import java.sql.Timestamp;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Random;
import java.util.Set;

@Component
public class JobPostSchemaBootstrap implements ApplicationRunner {

    private static final int TARGET_JOB_COUNT = 70;
    private static final long RANDOM_SEED = 20260705L;

    private static final String[] JOB_TITLES = {
            "Java后端开发工程师",
            "前端架构师",
            "NLP算法专家",
            "商业化产品经理",
            "UI/UX设计师",
            "自动化测试工程师(QA)",
            "大数据分析师",
            "云原生运维工程师(SRE)"
    };

    private static final String[] SALARY_BANDS = {
            "12-18K",
            "15-25K",
            "20-35K",
            "30-50K",
            "45-70K"
    };

    private static final String[] CITIES = {
            "北京",
            "上海",
            "深圳",
            "杭州",
            "广州",
            "成都",
            "贵阳",
            "武汉"
    };

    private static final String[] EXPERIENCES = {
            "应届生",
            "1-3年",
            "3-5年",
            "5-10年",
            "经验不限"
    };

    private static final String[] EDUCATIONS = {
            "大专",
            "本科",
            "硕士",
            "博士",
            "学历不限"
    };

    private static final String[] COMPANY_PREFIXES = {
            "智聘",
            "云枢",
            "深链",
            "数航",
            "曜石",
            "星阔",
            "极客",
            "橙聘",
            "远川",
            "沐川"
    };

    private static final String[] COMPANY_SUFFIXES = {
            "科技",
            "数科",
            "智能",
            "信息",
            "软件",
            "互联",
            "网络",
            "数据"
    };

    private static final String[] BUSINESS_SCENES = {
            "招聘中台",
            "商业化增长",
            "企业服务",
            "推荐引擎",
            "数据驾驶舱",
            "候选人体验",
            "组织协同",
            "智能筛选"
    };

    private final JdbcTemplate jdbcTemplate;

    public JobPostSchemaBootstrap(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    @Override
    public void run(ApplicationArguments args) {
        ensureSchema();
        backfillExistingJobs();
        syncGeneratedJobs();
    }

    private void ensureSchema() {
        ensureColumn("company_name", "company_name varchar(128) DEFAULT NULL COMMENT 'company name'");
        ensureColumn("city", "city varchar(64) DEFAULT NULL COMMENT 'job city'");
        ensureColumn("job_category", "job_category varchar(64) DEFAULT NULL COMMENT 'job category'");
        ensureColumn("salary_min", "salary_min int DEFAULT NULL COMMENT 'monthly salary min'");
        ensureColumn("salary_max", "salary_max int DEFAULT NULL COMMENT 'monthly salary max'");
        ensureColumn("experience_requirement", "experience_requirement varchar(64) DEFAULT NULL COMMENT 'experience requirement'");
        ensureColumn("education_requirement", "education_requirement varchar(64) DEFAULT NULL COMMENT 'education requirement'");

        ensureIndex("idx_job_city_category_status",
                "CREATE INDEX idx_job_city_category_status ON job_post(city, job_category, status, urgent_flag, create_time)");
    }

    private void ensureColumn(String columnName, String definition) {
        if (!columnExists(columnName)) {
            jdbcTemplate.execute("ALTER TABLE job_post ADD COLUMN " + definition);
        }
    }

    private boolean columnExists(String columnName) {
        Integer count = jdbcTemplate.queryForObject(
                "SELECT COUNT(*) FROM information_schema.columns " +
                        "WHERE table_schema = DATABASE() AND table_name = 'job_post' AND column_name = ?",
                Integer.class,
                columnName
        );
        return count != null && count > 0;
    }

    private void ensureIndex(String indexName, String ddl) {
        Integer count = jdbcTemplate.queryForObject(
                "SELECT COUNT(*) FROM information_schema.statistics " +
                        "WHERE table_schema = DATABASE() AND table_name = 'job_post' AND index_name = ?",
                Integer.class,
                indexName
        );
        if (count == null || count == 0) {
            jdbcTemplate.execute(ddl);
        }
    }

    private void backfillExistingJobs() {
        List<Map<String, Object>> rows = jdbcTemplate.queryForList(
                "SELECT id, title, description, required_skills FROM job_post"
        );
        for (Map<String, Object> row : rows) {
            Long id = row.get("id") == null ? null : ((Number) row.get("id")).longValue();
            if (id == null) {
                continue;
            }
            String title = row.get("title") == null ? "" : String.valueOf(row.get("title"));
            String description = row.get("description") == null ? "" : String.valueOf(row.get("description"));
            String requiredSkills = row.get("required_skills") == null ? "" : String.valueOf(row.get("required_skills"));
            JobProfile profile = deriveProfile(title, description, requiredSkills);

            jdbcTemplate.update(
                    "UPDATE job_post SET " +
                            "company_name = COALESCE(NULLIF(company_name, ''), ?), " +
                            "city = COALESCE(NULLIF(city, ''), ?), " +
                            "job_category = COALESCE(NULLIF(job_category, ''), ?), " +
                            "salary_min = COALESCE(salary_min, ?), " +
                            "salary_max = COALESCE(salary_max, ?), " +
                            "experience_requirement = COALESCE(NULLIF(experience_requirement, ''), ?), " +
                            "education_requirement = COALESCE(NULLIF(education_requirement, ''), ?) " +
                            "WHERE id = ?",
                    profile.companyName(),
                    profile.city(),
                    profile.jobCategory(),
                    profile.salaryMin(),
                    profile.salaryMax(),
                    profile.experienceRequirement(),
                    profile.educationRequirement(),
                    id
            );
        }
    }

    private void syncGeneratedJobs() {
        List<RoleProfile> profiles = buildRoleProfiles();
        List<GeneratedJob> jobs = buildGeneratedJobs(profiles);
        upsertJobs(jobs);
        cleanupExtraGeneratedJobs();
    }

    private List<RoleProfile> buildRoleProfiles() {
        List<RoleProfile> profiles = new ArrayList<>();
        profiles.add(new RoleProfile(
                JOB_TITLES[0],
                "后端开发",
                new String[]{"Spring Boot", "MySQL", "Redis", "微服务", "消息队列"},
                new String[]{"1-3年", "3-5年", "5-10年"},
                new String[]{"本科", "硕士"},
                "负责%s相关后端服务研发，推进核心链路的稳定性、吞吐能力与交付效率提升。"
        ));
        profiles.add(new RoleProfile(
                JOB_TITLES[1],
                "前端开发",
                new String[]{"Vue3", "TypeScript", "Vite", "前端工程化", "可视化"},
                new String[]{"3-5年", "5-10年"},
                new String[]{"本科", "硕士"},
                "负责%s前端架构设计，统一组件规范、性能治理与复杂交互体验落地。"
        ));
        profiles.add(new RoleProfile(
                JOB_TITLES[2],
                "算法/AI",
                new String[]{"Python", "NLP", "Transformers", "向量检索", "Pytorch"},
                new String[]{"3-5年", "5-10年"},
                new String[]{"硕士", "博士"},
                "负责%s语义理解、信息抽取与模型优化，推动中文招聘语料效果持续提升。"
        ));
        profiles.add(new RoleProfile(
                JOB_TITLES[3],
                "产品经理",
                new String[]{"商业化", "B端产品", "数据分析", "增长策略", "PRD"},
                new String[]{"1-3年", "3-5年", "5-10年"},
                new String[]{"本科", "硕士"},
                "负责%s商业化产品规划，联动销售、运营与研发形成增长闭环。"
        ));
        profiles.add(new RoleProfile(
                JOB_TITLES[4],
                "设计/视觉",
                new String[]{"Figma", "交互设计", "设计系统", "用户研究", "高保真原型"},
                new String[]{"应届生", "1-3年", "3-5年"},
                new String[]{"本科", "硕士", "学历不限"},
                "负责%s体验设计，输出统一视觉规范、交互方案和关键页面高保真稿。"
        ));
        profiles.add(new RoleProfile(
                JOB_TITLES[5],
                "运维/测试",
                new String[]{"自动化测试", "Playwright", "接口测试", "CI/CD", "质量平台"},
                new String[]{"应届生", "1-3年", "3-5年"},
                new String[]{"大专", "本科", "学历不限"},
                "负责%s自动化测试体系建设，覆盖接口、回归、巡检与质量门禁治理。"
        ));
        profiles.add(new RoleProfile(
                JOB_TITLES[6],
                "数据分析",
                new String[]{"SQL", "Python", "数据建模", "BI", "Tableau"},
                new String[]{"1-3年", "3-5年", "经验不限"},
                new String[]{"本科", "硕士", "学历不限"},
                "负责%s数据分析与经营看板建设，支持业务诊断、转化优化与策略复盘。"
        ));
        profiles.add(new RoleProfile(
                JOB_TITLES[7],
                "运维/测试",
                new String[]{"Kubernetes", "Docker", "Prometheus", "Linux", "云原生"},
                new String[]{"1-3年", "3-5年", "5-10年"},
                new String[]{"本科", "硕士", "学历不限"},
                "负责%s云原生基础设施治理，提升发布效率、监控可观测性与系统韧性。"
        ));
        return profiles;
    }

    private List<GeneratedJob> buildGeneratedJobs(List<RoleProfile> profiles) {
        Random random = new Random(RANDOM_SEED);
        List<GeneratedJob> jobs = new ArrayList<>();
        Set<String> uniqueKeys = new LinkedHashSet<>();
        int id = 1;
        int guard = 0;

        while (jobs.size() < TARGET_JOB_COUNT && guard < 5000) {
            guard++;
            RoleProfile profile = profiles.get(random.nextInt(profiles.size()));
            String city = pickOne(CITIES, random);
            String salaryBand = pickOne(SALARY_BANDS, random);
            String experience = pickOne(profile.experienceOptions(), random);
            String education = pickOne(profile.educationOptions(), random);
            String companyName = buildCompanyName(city, random);
            String scene = pickOne(BUSINESS_SCENES, random);
            String uniqueKey = profile.title() + "|" + city + "|" + salaryBand + "|" + experience + "|" + education + "|" + companyName;
            if (!uniqueKeys.add(uniqueKey)) {
                continue;
            }

            int[] salaryRange = parseSalaryBand(salaryBand);
            String requiredSkills = String.join(",", profile.skills());
            String description = buildDescription(profile, city, experience, education, scene, random);
            LocalDateTime createTime = LocalDateTime.of(2026, 6, 1, 9, 0)
                    .plusHours(jobs.size() * 3L)
                    .plusMinutes(random.nextInt(45));
            LocalDateTime updateTime = createTime.plusDays(random.nextInt(10)).plusHours(random.nextInt(6));
            int urgentFlag = random.nextDouble() < urgentProbability(profile.title()) ? 1 : 0;

            jobs.add(new GeneratedJob(
                    (long) id++,
                    profile.title(),
                    companyName,
                    city,
                    profile.category(),
                    salaryRange[0],
                    salaryRange[1],
                    experience,
                    education,
                    description,
                    requiredSkills,
                    "OPEN",
                    urgentFlag,
                    createTime,
                    updateTime
            ));
        }
        return jobs;
    }

    private void upsertJobs(List<GeneratedJob> jobs) {
        String sql = "INSERT INTO job_post " +
                "(id, title, company_name, city, job_category, salary_min, salary_max, experience_requirement, education_requirement, " +
                "description, required_skills, status, urgent_flag, create_time, update_time) " +
                "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?) " +
                "ON DUPLICATE KEY UPDATE " +
                "title = VALUES(title), " +
                "company_name = VALUES(company_name), " +
                "city = VALUES(city), " +
                "job_category = VALUES(job_category), " +
                "salary_min = VALUES(salary_min), " +
                "salary_max = VALUES(salary_max), " +
                "experience_requirement = VALUES(experience_requirement), " +
                "education_requirement = VALUES(education_requirement), " +
                "description = VALUES(description), " +
                "required_skills = VALUES(required_skills), " +
                "status = VALUES(status), " +
                "urgent_flag = VALUES(urgent_flag), " +
                "create_time = VALUES(create_time), " +
                "update_time = VALUES(update_time)";

        List<Object[]> batchArgs = new ArrayList<>();
        for (GeneratedJob job : jobs) {
            batchArgs.add(new Object[]{
                    job.id(),
                    job.title(),
                    job.companyName(),
                    job.city(),
                    job.jobCategory(),
                    job.salaryMin(),
                    job.salaryMax(),
                    job.experienceRequirement(),
                    job.educationRequirement(),
                    job.description(),
                    job.requiredSkills(),
                    job.status(),
                    job.urgentFlag(),
                    Timestamp.valueOf(job.createTime()),
                    Timestamp.valueOf(job.updateTime())
            });
        }
        jdbcTemplate.batchUpdate(sql, batchArgs);
    }

    private void cleanupExtraGeneratedJobs() {
        jdbcTemplate.update(
                "DELETE FROM job_post WHERE id > ? " +
                        "AND id NOT IN (SELECT DISTINCT job_post_id FROM biz_application WHERE job_post_id IS NOT NULL) " +
                        "AND id NOT IN (SELECT DISTINCT job_post_id FROM biz_offer WHERE job_post_id IS NOT NULL)",
                TARGET_JOB_COUNT
        );
    }

    private JobProfile deriveProfile(String title, String description, String requiredSkills) {
        String text = (StrUtil.blankToDefault(title, "") + " "
                + StrUtil.blankToDefault(description, "") + " "
                + StrUtil.blankToDefault(requiredSkills, "")).toLowerCase();

        String category = "后端开发";
        String companyName = "智聘科技";
        String city = "上海";
        int salaryMin = 15000;
        int salaryMax = 25000;
        String experienceRequirement = "1-3年";
        String educationRequirement = "本科";

        if (text.contains("nlp") || text.contains("算法")) {
            category = "算法/AI";
            companyName = "深链智能";
            city = "北京";
            salaryMin = 30000;
            salaryMax = 50000;
            experienceRequirement = "3-5年";
            educationRequirement = "硕士";
        } else if (text.contains("前端") || text.contains("vue") || text.contains("ux") || text.contains("设计")) {
            category = text.contains("设计") ? "设计/视觉" : "前端开发";
            companyName = "曜石互联";
            city = "杭州";
            salaryMin = 15000;
            salaryMax = 35000;
            experienceRequirement = "1-3年";
            educationRequirement = "本科";
        } else if (text.contains("产品") || text.contains("商业化")) {
            category = "产品经理";
            companyName = "橙聘数科";
            city = "上海";
            salaryMin = 20000;
            salaryMax = 35000;
            experienceRequirement = "3-5年";
            educationRequirement = "本科";
        } else if (text.contains("测试") || text.contains("qa") || text.contains("sre") || text.contains("运维")) {
            category = "运维/测试";
            companyName = "云枢科技";
            city = "深圳";
            salaryMin = 12000;
            salaryMax = 30000;
            experienceRequirement = "1-3年";
            educationRequirement = "大专";
        } else if (text.contains("数据") || text.contains("bi")) {
            category = "数据分析";
            companyName = "数航数据";
            city = "广州";
            salaryMin = 15000;
            salaryMax = 30000;
            experienceRequirement = "1-3年";
            educationRequirement = "本科";
        }

        return new JobProfile(companyName, city, category, salaryMin, salaryMax, experienceRequirement, educationRequirement);
    }

    private String buildCompanyName(String city, Random random) {
        String prefix = COMPANY_PREFIXES[random.nextInt(COMPANY_PREFIXES.length)];
        String suffix = COMPANY_SUFFIXES[random.nextInt(COMPANY_SUFFIXES.length)];
        if (random.nextDouble() < 0.35) {
            return city + prefix + suffix;
        }
        return prefix + suffix;
    }

    private String buildDescription(RoleProfile profile,
                                    String city,
                                    String experience,
                                    String education,
                                    String scene,
                                    Random random) {
        String firstSentence = String.format(profile.jdTemplate(), scene);
        String secondSentence;
        String title = profile.title();
        if (title.contains("Java")) {
            secondSentence = "你将参与接口设计、性能优化、故障定位和核心模块重构，和产品及测试共同推进高质量交付。";
        } else if (title.contains("前端")) {
            secondSentence = "你将负责复杂页面架构、组件抽象、动效体验和工程规范建设，持续提升用户转化效率。";
        } else if (title.contains("NLP")) {
            secondSentence = "你将结合业务反馈迭代样本策略、评估指标和实验方案，形成可落地的算法闭环。";
        } else if (title.contains("产品")) {
            secondSentence = "你将深度参与需求拆解、流程梳理、版本节奏管理与数据复盘，推动业务目标达成。";
        } else if (title.contains("设计")) {
            secondSentence = "你将和产品、研发共创关键路径体验，兼顾品牌一致性、可用性和商业化表达。";
        } else if (title.contains("测试")) {
            secondSentence = "你将沉淀可复用测试资产，完善质量看板和缺陷预警机制，保障核心链路稳定运行。";
        } else if (title.contains("数据")) {
            secondSentence = "你将负责指标定义、口径统一、归因分析和经营复盘，帮助团队找到增长抓手。";
        } else {
            secondSentence = "你将负责集群稳定性治理、发布流程优化和监控体系建设，保障业务在高峰期稳定运行。";
        }

        String thirdSentence = String.format("Base %s，优先考虑%s、%s背景候选人，要求具备良好的业务理解和跨团队协作能力。",
                city, experience, education);
        if (random.nextDouble() < 0.25) {
            thirdSentence += " 有招聘、企业服务或数据平台经验者加分。";
        }
        return firstSentence + secondSentence + thirdSentence;
    }

    private double urgentProbability(String title) {
        if (title.contains("NLP") || title.contains("前端架构师")) {
            return 0.32;
        }
        if (title.contains("Java") || title.contains("SRE")) {
            return 0.24;
        }
        return 0.16;
    }

    private int[] parseSalaryBand(String salaryBand) {
        String normalized = salaryBand.toUpperCase().replace("K", "");
        String[] parts = normalized.split("-");
        int min = Integer.parseInt(parts[0].trim()) * 1000;
        int max = Integer.parseInt(parts[1].trim()) * 1000;
        return new int[]{min, max};
    }

    private String pickOne(String[] values, Random random) {
        return values[random.nextInt(values.length)];
    }

    private record JobProfile(
            String companyName,
            String city,
            String jobCategory,
            Integer salaryMin,
            Integer salaryMax,
            String experienceRequirement,
            String educationRequirement
    ) {
    }

    private record RoleProfile(
            String title,
            String category,
            String[] skills,
            String[] experienceOptions,
            String[] educationOptions,
            String jdTemplate
    ) {
    }

    private record GeneratedJob(
            Long id,
            String title,
            String companyName,
            String city,
            String jobCategory,
            Integer salaryMin,
            Integer salaryMax,
            String experienceRequirement,
            String educationRequirement,
            String description,
            String requiredSkills,
            String status,
            Integer urgentFlag,
            LocalDateTime createTime,
            LocalDateTime updateTime
    ) {
    }
}
