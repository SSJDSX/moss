-- Demo mock data for Smart Recruit final presentation.
-- Notes:
-- 1. The application table only supports APPLIED / SCREENING / INTERVIEW / OFFERED / REJECTED.
-- 2. The requested "Offer pending" and "Hired" stages are represented by:
--    - biz_offer.status = CANDIDATE_PENDING
--    - biz_offer.status = CANDIDATE_ACCEPTED + biz_onboarding_profile.status = VERIFIED

INSERT INTO sys_user (id, username, password_hash, role_type, phone, email, create_time) VALUES
(7001, 'demo_admin', '123456', 1, '13810000001', 'demo_admin@smartrecruit.local', '2026-06-01 09:00:00'),
(7002, 'demo_hrbp', '123456', 2, '13810000002', 'demo_hrbp@smartrecruit.local', '2026-06-01 09:05:00'),
(7003, 'demo_manager', '123456', 4, '13810000003', 'demo_manager@smartrecruit.local', '2026-06-01 09:10:00'),
(7004, 'demo_interviewer_a', '123456', 6, '13810000004', 'demo_interviewer_a@smartrecruit.local', '2026-06-01 09:15:00'),
(7005, 'demo_interviewer_b', '123456', 6, '13810000005', 'demo_interviewer_b@smartrecruit.local', '2026-06-01 09:20:00')
ON DUPLICATE KEY UPDATE
username = VALUES(username),
password_hash = VALUES(password_hash),
role_type = VALUES(role_type),
phone = VALUES(phone),
email = VALUES(email),
create_time = VALUES(create_time);

INSERT INTO sys_user (id, username, password_hash, role_type, phone, email, create_time) VALUES
(7101, 'demo_candidate_01', '123456', 3, '13920000001', 'linan01@demo.local', '2026-06-03 09:00:00'),
(7102, 'demo_candidate_02', '123456', 3, '13920000002', 'zhouyi02@demo.local', '2026-06-03 09:05:00'),
(7103, 'demo_candidate_03', '123456', 3, '13920000003', 'chenxi03@demo.local', '2026-06-03 09:10:00'),
(7104, 'demo_candidate_04', '123456', 3, '13920000004', 'wangshu04@demo.local', '2026-06-03 09:15:00'),
(7105, 'demo_candidate_05', '123456', 3, '13920000005', 'luyao05@demo.local', '2026-06-03 09:20:00'),
(7106, 'demo_candidate_06', '123456', 3, '13920000006', 'gaohan06@demo.local', '2026-06-03 09:25:00'),
(7107, 'demo_candidate_07', '123456', 3, '13920000007', 'xieyu07@demo.local', '2026-06-03 09:30:00'),
(7108, 'demo_candidate_08', '123456', 3, '13920000008', 'pengfei08@demo.local', '2026-06-03 09:35:00'),
(7109, 'demo_candidate_09', '123456', 3, '13920000009', 'suning09@demo.local', '2026-06-03 09:40:00'),
(7110, 'demo_candidate_10', '123456', 3, '13920000010', 'liangchen10@demo.local', '2026-06-03 09:45:00'),
(7111, 'demo_candidate_11', '123456', 3, '13920000011', 'qiaomu11@demo.local', '2026-06-03 09:50:00'),
(7112, 'demo_candidate_12', '123456', 3, '13920000012', 'helin12@demo.local', '2026-06-03 09:55:00'),
(7113, 'demo_candidate_13', '123456', 3, '13920000013', 'ruoxin13@demo.local', '2026-06-03 10:00:00'),
(7114, 'demo_candidate_14', '123456', 3, '13920000014', 'tangyuan14@demo.local', '2026-06-03 10:05:00'),
(7115, 'demo_candidate_15', '123456', 3, '13920000015', 'zhiru15@demo.local', '2026-06-03 10:10:00')
ON DUPLICATE KEY UPDATE
username = VALUES(username),
password_hash = VALUES(password_hash),
role_type = VALUES(role_type),
phone = VALUES(phone),
email = VALUES(email),
create_time = VALUES(create_time);

INSERT INTO job_post (
  id, title, company_name, city, job_category, salary_min, salary_max,
  experience_requirement, education_requirement, description, required_skills,
  status, urgent_flag, create_time, update_time
) VALUES
(8001, '高级前端工程师', '智链招聘云', '北京', '前端开发', 22000, 32000, '3-5年', '本科及以上', '负责候选人门户、职位大厅和大屏看板的前端架构升级，提升交互体验与渲染性能。', 'Vue3,TypeScript,Element Plus,ECharts,Vite', 'OPEN', 1, '2026-06-10 09:00:00', '2026-06-30 18:00:00'),
(8002, 'Java后端工程师', '云聘科技', '上海', '后端开发', 20000, 30000, '3-5年', '本科及以上', '负责招聘核心业务流转、权限模型、简历解析服务和高并发接口开发。', 'Java,Spring Boot,MyBatis-Plus,MySQL,Redis', 'OPEN', 1, '2026-06-10 09:10:00', '2026-06-30 18:10:00'),
(8003, '产品经理', '橙职数字', '杭州', '产品经理', 18000, 26000, '3-5年', '本科及以上', '负责招聘工作流、Offer流转和企业后台体验设计，联动HR与业务主管需求。', 'B端产品,流程设计,原型设计,数据分析,PRD', 'OPEN', 0, '2026-06-10 09:20:00', '2026-06-30 18:20:00'),
(8004, '算法工程师', '深链智能', '深圳', '算法', 26000, 42000, '3-5年', '硕士及以上', '负责简历解析、岗位匹配、面试问题生成等AI能力的训练与评估。', 'Python,Machine Learning,NLP,向量检索,DeepSeek', 'OPEN', 1, '2026-06-10 09:30:00', '2026-06-30 18:30:00'),
(8005, '测试开发工程师', '智聘互联', '广州', '测试', 16000, 24000, '1-3年', '本科及以上', '负责招聘平台接口自动化、回归测试和质量平台建设。', 'Java,Python,接口测试,自动化测试,JMeter', 'OPEN', 0, '2026-06-10 09:40:00', '2026-06-30 18:40:00'),
(8006, '运维开发工程师', '云枢供应链', '成都', '运维', 18000, 28000, '3-5年', '本科及以上', '负责业务系统发布、容器平台治理、日志监控与稳定性建设。', 'Linux,Docker,Kubernetes,Prometheus,Shell', 'OPEN', 0, '2026-06-10 09:50:00', '2026-06-30 18:50:00'),
(8007, '数据分析师', '数航人才', '南京', '数据分析', 17000, 25000, '1-3年', '本科及以上', '负责投递转化分析、招聘漏斗建模、业务报表和看板指标体系。', 'SQL,Python,PowerBI,ECharts,统计分析', 'OPEN', 0, '2026-06-10 10:00:00', '2026-06-30 19:00:00'),
(8008, '资深Java开发工程师', '慧选科技', '苏州', '后端开发', 24000, 36000, '5年以上', '本科及以上', '负责职位管理、简历池和AI中台服务的稳定性与架构演进。', 'Java,Spring Cloud,MySQL,Redis,消息队列', 'OPEN', 1, '2026-06-10 10:10:00', '2026-06-30 19:10:00'),
(8009, 'AI应用工程师', '深链智能', '武汉', 'AI工程', 23000, 34000, '1-3年', '本科及以上', '负责将大模型能力接入招聘场景，联调解析、推优与Copilot模块。', 'Prompt Engineering,Python,FastAPI,DeepSeek,JSON', 'OPEN', 1, '2026-06-10 10:20:00', '2026-06-30 19:20:00'),
(8010, '产品运营专家', '智链招聘云', '北京', '运营', 15000, 22000, '3-5年', '本科及以上', '负责职位运营策略、B端客户活跃度提升和候选人体验优化。', '数据运营,用户增长,活动策划,流程优化,CRM', 'OPEN', 0, '2026-06-10 10:30:00', '2026-06-30 19:30:00'),
(8011, '前端架构师', '云聘科技', '上海', '前端开发', 28000, 42000, '5年以上', '本科及以上', '负责前端工程化、低代码表单和企业后台复杂交互设计。', 'Vue3,TypeScript,微前端,性能优化,工程化', 'OPEN', 1, '2026-06-10 10:40:00', '2026-06-30 19:40:00'),
(8012, '微服务后端工程师', '橙职数字', '杭州', '后端开发', 21000, 32000, '3-5年', '本科及以上', '负责应用状态机、审批流和接口治理，支撑招聘业务快速迭代。', 'Java,Spring Boot,MyBatis,MySQL,Redis', 'OPEN', 0, '2026-06-10 10:50:00', '2026-06-30 19:50:00'),
(8013, '数据产品经理', '数航人才', '深圳', '产品经理', 20000, 30000, '3-5年', '本科及以上', '负责招聘数据产品、BI指标口径和可视化分析体验设计。', '数据产品,SQL,仪表盘设计,需求分析,Axure', 'OPEN', 0, '2026-06-10 11:00:00', '2026-06-30 20:00:00'),
(8014, 'SDET工程师', '智聘互联', '广州', '测试', 18000, 27000, '3-5年', '本科及以上', '负责业务稳定性保障、端到端自动化回归和性能质量治理。', 'Selenium,Playwright,接口自动化,性能测试,CI/CD', 'OPEN', 0, '2026-06-10 11:10:00', '2026-06-30 20:10:00'),
(8015, 'NLP算法工程师', '深链智能', '成都', '算法', 30000, 45000, '3-5年', '硕士及以上', '负责中文简历信息抽取、技能标签生成和语义匹配模型优化。', 'Python,NLP,Transformers,Pytorch,信息抽取', 'OPEN', 1, '2026-06-10 11:20:00', '2026-06-30 20:20:00'),
(8016, '平台运维工程师', '云枢供应链', '南京', '运维', 15000, 23000, '1-3年', '本科及以上', '负责云资源治理、灰度发布、日志追踪和高可用值班体系。', 'Linux,Docker,Nginx,监控告警,脚本开发', 'OPEN', 0, '2026-06-10 11:30:00', '2026-06-30 20:30:00'),
(8017, 'UI设计师', '慧选科技', '苏州', '设计', 13000, 19000, '1-3年', '本科及以上', '负责招聘平台视觉系统、表单体验和数据页面信息层级优化。', 'Figma,交互设计,UI设计,设计系统,可用性', 'OPEN', 0, '2026-06-10 11:40:00', '2026-06-30 20:40:00'),
(8018, 'HRBP', '智聘互联', '武汉', '人力资源', 14000, 22000, '3-5年', '本科及以上', '负责业务部门招聘推进、HC协同和人才盘点，联动用人部门完成交付。', '招聘流程,人才评估,沟通协调,数据复盘,组织协作', 'OPEN', 0, '2026-06-10 11:50:00', '2026-06-30 20:50:00'),
(8019, 'BI开发工程师', '数航人才', '北京', '数据分析', 21000, 31000, '3-5年', '本科及以上', '负责招聘驾驶舱数据集市、漏斗模型和高层经营分析支持。', 'SQL,ETL,Data Warehouse,Tableau,ECharts', 'OPEN', 1, '2026-06-10 12:00:00', '2026-06-30 21:00:00'),
(8020, '销售运营专员', '云聘科技', '上海', '运营', 12000, 18000, '1-3年', '本科及以上', '负责客户商机跟进、销售线索分层和招聘产品交付协同。', '销售运营,Excel,CRM,数据整理,跨部门沟通', 'OPEN', 0, '2026-06-10 12:10:00', '2026-06-30 21:10:00')
ON DUPLICATE KEY UPDATE
title = VALUES(title),
company_name = VALUES(company_name),
city = VALUES(city),
job_category = VALUES(job_category),
salary_min = VALUES(salary_min),
salary_max = VALUES(salary_max),
experience_requirement = VALUES(experience_requirement),
education_requirement = VALUES(education_requirement),
description = VALUES(description),
required_skills = VALUES(required_skills),
status = VALUES(status),
urgent_flag = VALUES(urgent_flag),
create_time = VALUES(create_time),
update_time = VALUES(update_time);

INSERT INTO cv_resume (id, user_id, original_file_url, ai_parsed_json, core_skills, update_time) VALUES
(9001, 7101, '/resume/demo_candidate_01_frontend.pdf', '{"name":"林安","phone":"13920000001","education":"本科","recentCompany":"星帆互动","coreSkills":["Vue3","TypeScript","ECharts","Element Plus","Vite"]}', 'Vue3,TypeScript,ECharts,Element Plus,Vite', '2026-06-24 10:00:00'),
(9002, 7102, '/resume/demo_candidate_02_backend.pdf', '{"name":"周易","phone":"13920000002","education":"本科","recentCompany":"青禾科技","coreSkills":["Java","Spring Boot","MySQL","Redis","Docker"]}', 'Java,Spring Boot,MySQL,Redis,Docker', '2026-06-24 10:05:00'),
(9003, 7103, '/resume/demo_candidate_03_algorithm.pdf', '{"name":"晨曦","phone":"13920000003","education":"硕士","recentCompany":"深识算法","coreSkills":["Python","NLP","Pytorch","向量检索","DeepSeek"]}', 'Python,NLP,Pytorch,向量检索,DeepSeek', '2026-06-24 10:10:00'),
(9004, 7104, '/resume/demo_candidate_04_test.pdf', '{"name":"望舒","phone":"13920000004","education":"本科","recentCompany":"质点软件","coreSkills":["Playwright","接口测试","自动化测试","JMeter","CI/CD"]}', 'Playwright,接口测试,自动化测试,JMeter,CI/CD', '2026-06-24 10:15:00'),
(9005, 7105, '/resume/demo_candidate_05_data.pdf', '{"name":"鹿遥","phone":"13920000005","education":"本科","recentCompany":"数图信息","coreSkills":["SQL","Python","PowerBI","数据建模","Tableau"]}', 'SQL,Python,PowerBI,数据建模,Tableau', '2026-06-24 10:20:00'),
(9006, 7106, '/resume/demo_candidate_06_product.pdf', '{"name":"高涵","phone":"13920000006","education":"本科","recentCompany":"明策产品","coreSkills":["B端产品","需求分析","流程设计","Axure","数据分析"]}', 'B端产品,需求分析,流程设计,Axure,数据分析', '2026-06-24 10:25:00'),
(9007, 7107, '/resume/demo_candidate_07_java.pdf', '{"name":"谢宇","phone":"13920000007","education":"本科","recentCompany":"云拓平台","coreSkills":["Java","Spring Cloud","MyBatis","MySQL","Redis"]}', 'Java,Spring Cloud,MyBatis,MySQL,Redis', '2026-06-24 10:30:00'),
(9008, 7108, '/resume/demo_candidate_08_ai.pdf', '{"name":"鹏飞","phone":"13920000008","education":"本科","recentCompany":"灵思智能","coreSkills":["Prompt Engineering","Python","FastAPI","LLM","JSON"]}', 'Prompt Engineering,Python,FastAPI,LLM,JSON', '2026-06-24 10:35:00'),
(9009, 7109, '/resume/demo_candidate_09_architect.pdf', '{"name":"苏宁","phone":"13920000009","education":"本科","recentCompany":"鲸海网络","coreSkills":["Vue3","TypeScript","微前端","性能优化","工程化"]}', 'Vue3,TypeScript,微前端,性能优化,工程化', '2026-06-24 10:40:00'),
(9010, 7110, '/resume/demo_candidate_10_data_product.pdf', '{"name":"良辰","phone":"13920000010","education":"本科","recentCompany":"数策咨询","coreSkills":["数据产品","SQL","指标体系","需求分析","仪表盘设计"]}', '数据产品,SQL,指标体系,需求分析,仪表盘设计', '2026-06-24 10:45:00'),
(9011, 7111, '/resume/demo_candidate_11_microservice.pdf', '{"name":"乔木","phone":"13920000011","education":"本科","recentCompany":"微服科技","coreSkills":["Java","Spring Boot","Redis","消息队列","分布式系统"]}', 'Java,Spring Boot,Redis,消息队列,分布式系统', '2026-06-24 10:50:00'),
(9012, 7112, '/resume/demo_candidate_12_sdet.pdf', '{"name":"鹤林","phone":"13920000012","education":"本科","recentCompany":"火山质量","coreSkills":["Selenium","Playwright","性能测试","自动化框架","CI/CD"]}', 'Selenium,Playwright,性能测试,自动化框架,CI/CD', '2026-06-24 10:55:00'),
(9013, 7113, '/resume/demo_candidate_13_nlp.pdf', '{"name":"若昕","phone":"13920000013","education":"硕士","recentCompany":"言语智能","coreSkills":["Python","NLP","Transformers","Pytorch","信息抽取"]}', 'Python,NLP,Transformers,Pytorch,信息抽取', '2026-06-24 11:00:00'),
(9014, 7114, '/resume/demo_candidate_14_ops.pdf', '{"name":"汤圆","phone":"13920000014","education":"本科","recentCompany":"稳态运维","coreSkills":["Linux","Docker","Kubernetes","Prometheus","Shell"]}', 'Linux,Docker,Kubernetes,Prometheus,Shell', '2026-06-24 11:05:00'),
(9015, 7115, '/resume/demo_candidate_15_bi.pdf', '{"name":"知汝","phone":"13920000015","education":"本科","recentCompany":"星图数据","coreSkills":["SQL","ETL","Data Warehouse","Tableau","ECharts"]}', 'SQL,ETL,Data Warehouse,Tableau,ECharts', '2026-06-24 11:10:00')
ON DUPLICATE KEY UPDATE
user_id = VALUES(user_id),
original_file_url = VALUES(original_file_url),
ai_parsed_json = VALUES(ai_parsed_json),
core_skills = VALUES(core_skills),
update_time = VALUES(update_time);

INSERT INTO biz_application (id, user_id, resume_id, job_id, job_post_id, current_stage, status, ai_copilot_data, create_time, update_time) VALUES
(10001, 7101, 9001, 8001, 8001, 1, 'APPLIED', NULL, '2026-06-30 09:10:00', '2026-06-30 09:10:00'),
(10002, 7102, 9002, 8002, 8002, 1, 'APPLIED', NULL, '2026-06-30 10:20:00', '2026-06-30 10:20:00'),
(10003, 7103, 9003, 8004, 8004, 1, 'APPLIED', NULL, '2026-07-01 11:30:00', '2026-07-01 11:30:00'),
(10004, 7104, 9004, 8005, 8005, 1, 'APPLIED', NULL, '2026-07-01 14:05:00', '2026-07-01 14:05:00'),
(10005, 7105, 9005, 8007, 8007, 1, 'APPLIED', NULL, '2026-07-02 09:40:00', '2026-07-02 09:40:00'),
(10006, 7106, 9006, 8003, 8003, 2, 'SCREENING', NULL, '2026-06-27 09:00:00', '2026-06-29 18:20:00'),
(10007, 7107, 9007, 8008, 8008, 2, 'SCREENING', NULL, '2026-06-27 10:00:00', '2026-06-29 18:40:00'),
(10008, 7108, 9008, 8009, 8009, 2, 'SCREENING', NULL, '2026-06-28 10:10:00', '2026-06-30 09:00:00'),
(10009, 7109, 9009, 8011, 8011, 2, 'SCREENING', NULL, '2026-06-28 11:20:00', '2026-06-30 10:30:00'),
(10010, 7110, 9010, 8013, 8013, 2, 'SCREENING', NULL, '2026-06-29 08:45:00', '2026-06-30 11:15:00'),
(10011, 7111, 9011, 8012, 8012, 3, 'INTERVIEW', '{"radar":{"skillMatch":82,"experienceMatch":78,"communicationRisk":35,"stabilityRisk":28,"learningAbility":86}}', '2026-06-24 09:30:00', '2026-06-29 15:00:00'),
(10012, 7112, 9012, 8014, 8014, 3, 'INTERVIEW', '{"radar":{"skillMatch":80,"experienceMatch":74,"communicationRisk":30,"stabilityRisk":25,"learningAbility":83}}', '2026-06-24 10:00:00', '2026-06-29 16:20:00'),
(10013, 7113, 9013, 8015, 8015, 3, 'INTERVIEW', '{"radar":{"skillMatch":91,"experienceMatch":88,"communicationRisk":22,"stabilityRisk":24,"learningAbility":92}}', '2026-06-23 09:20:00', '2026-06-28 17:30:00'),
(10014, 7114, 9014, 8016, 8016, 3, 'INTERVIEW', '{"radar":{"skillMatch":77,"experienceMatch":72,"communicationRisk":33,"stabilityRisk":29,"learningAbility":79}}', '2026-06-23 13:00:00', '2026-06-28 18:10:00'),
(10015, 7115, 9015, 8019, 8019, 3, 'INTERVIEW', '{"radar":{"skillMatch":85,"experienceMatch":82,"communicationRisk":27,"stabilityRisk":21,"learningAbility":88}}', '2026-06-22 11:30:00', '2026-06-27 17:20:00'),
(10016, 7101, 9001, 8006, 8006, 4, 'OFFERED', '{"radar":{"skillMatch":79,"experienceMatch":76,"communicationRisk":26,"stabilityRisk":24,"learningAbility":84}}', '2026-06-19 09:00:00', '2026-06-27 19:10:00'),
(10017, 7102, 9002, 8010, 8010, 4, 'OFFERED', '{"radar":{"skillMatch":74,"experienceMatch":71,"communicationRisk":29,"stabilityRisk":31,"learningAbility":77}}', '2026-06-18 10:20:00', '2026-06-26 19:40:00'),
(10018, 7103, 9003, 8017, 8017, 4, 'OFFERED', '{"radar":{"skillMatch":88,"experienceMatch":84,"communicationRisk":20,"stabilityRisk":22,"learningAbility":90}}', '2026-06-18 11:10:00', '2026-06-26 20:20:00'),
(10019, 7104, 9004, 8018, 8018, 4, 'OFFERED', '{"radar":{"skillMatch":76,"experienceMatch":80,"communicationRisk":24,"stabilityRisk":20,"learningAbility":82}}', '2026-06-17 09:40:00', '2026-06-25 18:10:00'),
(10020, 7105, 9005, 8020, 8020, 4, 'OFFERED', '{"radar":{"skillMatch":73,"experienceMatch":75,"communicationRisk":26,"stabilityRisk":19,"learningAbility":80}}', '2026-06-16 14:00:00', '2026-06-24 17:50:00')
ON DUPLICATE KEY UPDATE
user_id = VALUES(user_id),
resume_id = VALUES(resume_id),
job_id = VALUES(job_id),
job_post_id = VALUES(job_post_id),
current_stage = VALUES(current_stage),
status = VALUES(status),
ai_copilot_data = VALUES(ai_copilot_data),
create_time = VALUES(create_time),
update_time = VALUES(update_time);

INSERT INTO job_match_record (id, user_id, resume_id, job_post_id, score, evaluation, ai_raw_json, create_time) VALUES
(11001, 7101, 9001, 8001, 92, '前端工程化能力强，图表与组件经验匹配度高。', '{"score":92,"evaluation":"前端工程化能力强，图表与组件经验匹配度高。"}', '2026-06-30 09:12:00'),
(11002, 7102, 9002, 8002, 89, '后端基础扎实，数据库与缓存经验完整。', '{"score":89,"evaluation":"后端基础扎实，数据库与缓存经验完整。"}', '2026-06-30 10:22:00'),
(11003, 7103, 9003, 8004, 94, 'NLP与模型落地背景突出，算法岗位高度匹配。', '{"score":94,"evaluation":"NLP与模型落地背景突出，算法岗位高度匹配。"}', '2026-07-01 11:32:00'),
(11004, 7104, 9004, 8005, 83, '自动化测试经验丰富，压测能力还可继续加强。', '{"score":83,"evaluation":"自动化测试经验丰富，压测能力还可继续加强。"}', '2026-07-01 14:07:00'),
(11005, 7105, 9005, 8007, 87, '数据分析链路完整，报表与建模经验较好。', '{"score":87,"evaluation":"数据分析链路完整，报表与建模经验较好。"}', '2026-07-02 09:42:00'),
(11006, 7106, 9006, 8003, 90, 'B端流程设计经验丰富，适合产品经理岗位。', '{"score":90,"evaluation":"B端流程设计经验丰富，适合产品经理岗位。"}', '2026-06-29 18:22:00'),
(11007, 7107, 9007, 8008, 88, '微服务与分布式经验较强，符合高级Java岗位。', '{"score":88,"evaluation":"微服务与分布式经验较强，符合高级Java岗位。"}', '2026-06-29 18:42:00'),
(11008, 7108, 9008, 8009, 91, 'LLM接入经验突出，适合AI应用工程岗位。', '{"score":91,"evaluation":"LLM接入经验突出，适合AI应用工程岗位。"}', '2026-06-30 09:02:00'),
(11009, 7109, 9009, 8011, 93, '架构视角完整，能够承担复杂前端治理。', '{"score":93,"evaluation":"架构视角完整，能够承担复杂前端治理。"}', '2026-06-30 10:32:00'),
(11010, 7110, 9010, 8013, 86, '数据产品与指标体系经验不错，业务理解较好。', '{"score":86,"evaluation":"数据产品与指标体系经验不错，业务理解较好。"}', '2026-06-30 11:17:00'),
(11011, 7111, 9011, 8012, 85, '服务治理能力较好，消息队列经验加分。', '{"score":85,"evaluation":"服务治理能力较好，消息队列经验加分。"}', '2026-06-29 15:02:00'),
(11012, 7112, 9012, 8014, 82, '测试框架经验扎实，业务覆盖能力良好。', '{"score":82,"evaluation":"测试框架经验扎实，业务覆盖能力良好。"}', '2026-06-29 16:22:00'),
(11013, 7113, 9013, 8015, 96, '中文NLP与信息抽取背景优秀，岗位匹配极高。', '{"score":96,"evaluation":"中文NLP与信息抽取背景优秀，岗位匹配极高。"}', '2026-06-28 17:32:00'),
(11014, 7114, 9014, 8016, 80, '运维体系经验完整，容器与监控能力较强。', '{"score":80,"evaluation":"运维体系经验完整，容器与监控能力较强。"}', '2026-06-28 18:12:00'),
(11015, 7115, 9015, 8019, 90, 'BI与数据仓库能力突出，适合驾驶舱建设。', '{"score":90,"evaluation":"BI与数据仓库能力突出，适合驾驶舱建设。"}', '2026-06-27 17:22:00'),
(11016, 7101, 9001, 8006, 78, '前端背景转运维开发，学习能力强但领域跨度较大。', '{"score":78,"evaluation":"前端背景转运维开发，学习能力强但领域跨度较大。"}', '2026-06-27 19:12:00'),
(11017, 7102, 9002, 8010, 75, '技术背景匹配运营岗位一般，但执行与沟通不错。', '{"score":75,"evaluation":"技术背景匹配运营岗位一般，但执行与沟通不错。"}', '2026-06-26 19:42:00'),
(11018, 7103, 9003, 8017, 72, '算法背景与设计岗位不完全匹配，但审美表达较好。', '{"score":72,"evaluation":"算法背景与设计岗位不完全匹配，但审美表达较好。"}', '2026-06-26 20:22:00'),
(11019, 7104, 9004, 8018, 84, '招聘协调和流程意识较好，HRBP岗位适配度中上。', '{"score":84,"evaluation":"招聘协调和流程意识较好，HRBP岗位适配度中上。"}', '2026-06-25 18:12:00'),
(11020, 7105, 9005, 8020, 79, '数据基础较好，适合销售运营的数据支持方向。', '{"score":79,"evaluation":"数据基础较好，适合销售运营的数据支持方向。"}', '2026-06-24 17:52:00')
ON DUPLICATE KEY UPDATE
user_id = VALUES(user_id),
resume_id = VALUES(resume_id),
job_post_id = VALUES(job_post_id),
score = VALUES(score),
evaluation = VALUES(evaluation),
ai_raw_json = VALUES(ai_raw_json),
create_time = VALUES(create_time);

INSERT INTO biz_application_log (id, application_id, from_status, to_status, operator_user_id, remark, create_time) VALUES
(12001, 10001, NULL, 'APPLIED', 7101, '候选人发起投递', '2026-06-30 09:10:00'),
(12002, 10002, NULL, 'APPLIED', 7102, '候选人发起投递', '2026-06-30 10:20:00'),
(12003, 10003, NULL, 'APPLIED', 7103, '候选人发起投递', '2026-07-01 11:30:00'),
(12004, 10004, NULL, 'APPLIED', 7104, '候选人发起投递', '2026-07-01 14:05:00'),
(12005, 10005, NULL, 'APPLIED', 7105, '候选人发起投递', '2026-07-02 09:40:00'),
(12006, 10006, NULL, 'APPLIED', 7106, '候选人发起投递', '2026-06-27 09:00:00'),
(12007, 10006, 'APPLIED', 'SCREENING', 7002, '初筛通过', '2026-06-29 18:20:00'),
(12008, 10007, NULL, 'APPLIED', 7107, '候选人发起投递', '2026-06-27 10:00:00'),
(12009, 10007, 'APPLIED', 'SCREENING', 7002, '简历筛选通过', '2026-06-29 18:40:00'),
(12010, 10008, NULL, 'APPLIED', 7108, '候选人发起投递', '2026-06-28 10:10:00'),
(12011, 10008, 'APPLIED', 'SCREENING', 7002, '简历质量较高，进入初筛通过', '2026-06-30 09:00:00'),
(12012, 10009, NULL, 'APPLIED', 7109, '候选人发起投递', '2026-06-28 11:20:00'),
(12013, 10009, 'APPLIED', 'SCREENING', 7002, '进入筛选阶段', '2026-06-30 10:30:00'),
(12014, 10010, NULL, 'APPLIED', 7110, '候选人发起投递', '2026-06-29 08:45:00'),
(12015, 10010, 'APPLIED', 'SCREENING', 7002, '业务侧认可背景', '2026-06-30 11:15:00'),
(12016, 10011, NULL, 'APPLIED', 7111, '候选人发起投递', '2026-06-24 09:30:00'),
(12017, 10011, 'APPLIED', 'SCREENING', 7002, '初筛通过', '2026-06-26 10:00:00'),
(12018, 10011, 'SCREENING', 'INTERVIEW', 7002, '安排技术面试', '2026-06-29 15:00:00'),
(12019, 10012, NULL, 'APPLIED', 7112, '候选人发起投递', '2026-06-24 10:00:00'),
(12020, 10012, 'APPLIED', 'SCREENING', 7002, '初筛通过', '2026-06-26 14:30:00'),
(12021, 10012, 'SCREENING', 'INTERVIEW', 7002, '安排一面', '2026-06-29 16:20:00'),
(12022, 10013, NULL, 'APPLIED', 7113, '候选人发起投递', '2026-06-23 09:20:00'),
(12023, 10013, 'APPLIED', 'SCREENING', 7002, '简历优秀，进入面试前评估', '2026-06-25 10:40:00'),
(12024, 10013, 'SCREENING', 'INTERVIEW', 7002, '安排算法面试', '2026-06-28 17:30:00'),
(12025, 10014, NULL, 'APPLIED', 7114, '候选人发起投递', '2026-06-23 13:00:00'),
(12026, 10014, 'APPLIED', 'SCREENING', 7002, '初筛通过', '2026-06-25 16:00:00'),
(12027, 10014, 'SCREENING', 'INTERVIEW', 7002, '安排技术沟通', '2026-06-28 18:10:00'),
(12028, 10015, NULL, 'APPLIED', 7115, '候选人发起投递', '2026-06-22 11:30:00'),
(12029, 10015, 'APPLIED', 'SCREENING', 7002, '进入业务初筛', '2026-06-24 15:20:00'),
(12030, 10015, 'SCREENING', 'INTERVIEW', 7002, '进入面试流程', '2026-06-27 17:20:00'),
(12031, 10016, NULL, 'APPLIED', 7101, '候选人发起投递', '2026-06-19 09:00:00'),
(12032, 10016, 'APPLIED', 'SCREENING', 7002, '初筛通过', '2026-06-21 11:00:00'),
(12033, 10016, 'SCREENING', 'INTERVIEW', 7002, '安排复试', '2026-06-24 14:10:00'),
(12034, 10016, 'INTERVIEW', 'OFFERED', 7002, '面试通过，进入Offer阶段', '2026-06-27 19:10:00'),
(12035, 10017, NULL, 'APPLIED', 7102, '候选人发起投递', '2026-06-18 10:20:00'),
(12036, 10017, 'APPLIED', 'SCREENING', 7002, '初筛通过', '2026-06-20 15:40:00'),
(12037, 10017, 'SCREENING', 'INTERVIEW', 7002, '安排复试', '2026-06-23 16:30:00'),
(12038, 10017, 'INTERVIEW', 'OFFERED', 7002, '完成复试，待下发Offer', '2026-06-26 19:40:00'),
(12039, 10018, NULL, 'APPLIED', 7103, '候选人发起投递', '2026-06-18 11:10:00'),
(12040, 10018, 'APPLIED', 'SCREENING', 7002, '初筛通过', '2026-06-20 13:20:00'),
(12041, 10018, 'SCREENING', 'INTERVIEW', 7002, '安排综合面', '2026-06-23 17:10:00'),
(12042, 10018, 'INTERVIEW', 'OFFERED', 7002, '面试通过，待确认Offer内容', '2026-06-26 20:20:00'),
(12043, 10019, NULL, 'APPLIED', 7104, '候选人发起投递', '2026-06-17 09:40:00'),
(12044, 10019, 'APPLIED', 'SCREENING', 7002, '初筛通过', '2026-06-19 14:50:00'),
(12045, 10019, 'SCREENING', 'INTERVIEW', 7002, '安排业务面', '2026-06-22 10:00:00'),
(12046, 10019, 'INTERVIEW', 'OFFERED', 7002, '业务面通过，进入Offer阶段', '2026-06-25 18:10:00'),
(12047, 10020, NULL, 'APPLIED', 7105, '候选人发起投递', '2026-06-16 14:00:00'),
(12048, 10020, 'APPLIED', 'SCREENING', 7002, '初筛通过', '2026-06-18 16:10:00'),
(12049, 10020, 'SCREENING', 'INTERVIEW', 7002, '安排综合面试', '2026-06-21 15:20:00'),
(12050, 10020, 'INTERVIEW', 'OFFERED', 7002, '综合面通过，准备发Offer', '2026-06-24 17:50:00')
ON DUPLICATE KEY UPDATE
application_id = VALUES(application_id),
from_status = VALUES(from_status),
to_status = VALUES(to_status),
operator_user_id = VALUES(operator_user_id),
remark = VALUES(remark),
create_time = VALUES(create_time);

INSERT INTO biz_interview_schedule (
  id, application_id, candidate_user_id, interviewer_user_id, scheduler_user_id,
  scheduled_time, duration_minutes, meeting_type, meeting_link, meeting_address,
  status, candidate_confirm_status, interviewer_confirm_status, candidate_notify_status,
  interviewer_notify_status, candidate_notify_time, interviewer_notify_time,
  candidate_confirm_time, interviewer_confirm_time, cancel_reason, remark, create_time, update_time
) VALUES
(13001, 10011, 7111, 7004, 7002, '2026-07-04 10:00:00', 60, 'ONLINE', 'https://meeting.demo/schedule/13001', '', 'PENDING', 'PENDING', 'CONFIRMED', 'SENT', 'SENT', '2026-07-02 12:00:00', '2026-07-02 12:05:00', NULL, '2026-07-02 12:30:00', '', '候选人待确认技术一面', '2026-06-29 15:10:00', '2026-07-02 12:30:00'),
(13002, 10012, 7112, 7005, 7002, '2026-07-03 14:30:00', 45, 'ONLINE', 'https://meeting.demo/schedule/13002', '', 'CONFIRMED', 'CONFIRMED', 'CONFIRMED', 'SENT', 'SENT', '2026-07-01 10:00:00', '2026-07-01 10:05:00', '2026-07-01 15:30:00', '2026-07-01 15:20:00', '', '双方已确认面试', '2026-06-29 16:30:00', '2026-07-01 15:30:00'),
(13003, 10013, 7113, 7004, 7002, '2026-07-02 19:00:00', 90, 'ONLINE', 'https://meeting.demo/schedule/13003', '', 'COMPLETED', 'CONFIRMED', 'CONFIRMED', 'SENT', 'SENT', '2026-06-29 09:00:00', '2026-06-29 09:10:00', '2026-06-29 18:00:00', '2026-06-29 18:05:00', '', '算法面试已完成', '2026-06-28 17:40:00', '2026-07-02 20:40:00'),
(13004, 10014, 7114, 7005, 7002, '2026-07-05 16:00:00', 60, 'OFFLINE', '', '南京市建邺区云谷中心A座12层', 'PENDING', 'PENDING', 'PENDING', 'SENT', 'SENT', '2026-07-02 09:00:00', '2026-07-02 09:05:00', NULL, NULL, '', '线下面试待双方确认', '2026-06-28 18:20:00', '2026-07-02 09:05:00'),
(13005, 10015, 7115, 7004, 7002, '2026-07-01 11:00:00', 45, 'PHONE', '', '', 'CANCELLED', 'DECLINED', 'CONFIRMED', 'SENT', 'SENT', '2026-06-29 10:10:00', '2026-06-29 10:12:00', '2026-06-30 18:30:00', '2026-06-30 11:00:00', '候选人临时出差，申请改期', '候选人拒绝当前安排', '2026-06-27 17:30:00', '2026-06-30 18:30:00'),
(13006, 10016, 7101, 7005, 7002, '2026-06-26 15:00:00', 60, 'ONLINE', 'https://meeting.demo/schedule/13006', '', 'COMPLETED', 'CONFIRMED', 'CONFIRMED', 'SENT', 'SENT', '2026-06-24 09:00:00', '2026-06-24 09:10:00', '2026-06-24 13:30:00', '2026-06-24 13:20:00', '', 'Offer前复试已结束', '2026-06-24 14:20:00', '2026-06-26 16:10:00')
ON DUPLICATE KEY UPDATE
application_id = VALUES(application_id),
candidate_user_id = VALUES(candidate_user_id),
interviewer_user_id = VALUES(interviewer_user_id),
scheduler_user_id = VALUES(scheduler_user_id),
scheduled_time = VALUES(scheduled_time),
duration_minutes = VALUES(duration_minutes),
meeting_type = VALUES(meeting_type),
meeting_link = VALUES(meeting_link),
meeting_address = VALUES(meeting_address),
status = VALUES(status),
candidate_confirm_status = VALUES(candidate_confirm_status),
interviewer_confirm_status = VALUES(interviewer_confirm_status),
candidate_notify_status = VALUES(candidate_notify_status),
interviewer_notify_status = VALUES(interviewer_notify_status),
candidate_notify_time = VALUES(candidate_notify_time),
interviewer_notify_time = VALUES(interviewer_notify_time),
candidate_confirm_time = VALUES(candidate_confirm_time),
interviewer_confirm_time = VALUES(interviewer_confirm_time),
cancel_reason = VALUES(cancel_reason),
remark = VALUES(remark),
create_time = VALUES(create_time),
update_time = VALUES(update_time);

INSERT INTO interview_evaluation (
  id, application_id, interviewer_user_id, technical_score, communication_score,
  potential_score, risk_notes, overall_comment, ai_suggestion_json, create_time, update_time
) VALUES
(14001, 10012, 7005, 84, 82, 80, '风险较低，主要关注自动化框架抽象深度。', '表现稳定，建议进入下一轮。', '{"hiringSuggestion":"HIRE","strengths":["自动化框架经验扎实","沟通清晰"],"risks":["架构思考可继续加强"],"nextStep":"安排二面沟通架构设计"}', '2026-07-03 16:20:00', '2026-07-03 16:20:00'),
(14002, 10013, 7004, 93, 88, 91, '无明显风险，候选人技术表达优秀。', '模型和信息抽取经验突出，建议尽快推进Offer。', '{"hiringSuggestion":"HIRE","strengths":["NLP能力强","业务理解到位"],"risks":["期望较高"],"nextStep":"推进薪资沟通"}', '2026-07-02 20:50:00', '2026-07-02 20:50:00'),
(14003, 10016, 7005, 81, 79, 84, '需要确认运维场景实战深度。', '综合表现不错，可以发起Offer审批。', '{"hiringSuggestion":"HIRE","strengths":["学习能力强","稳定性意识较好"],"risks":["运维经验跨度需核实"],"nextStep":"发起Offer审批"}', '2026-06-26 16:30:00', '2026-06-26 16:30:00'),
(14004, 10017, 7004, 75, 86, 78, '运营方向经验可进一步验证。', '沟通协同较好，适合业务推进型岗位。', '{"hiringSuggestion":"HOLD","strengths":["沟通协调较好","执行意识强"],"risks":["运营方法论需补足"],"nextStep":"安排业务主管复核"}', '2026-06-26 20:00:00', '2026-06-26 20:00:00'),
(14005, 10018, 7005, 72, 80, 76, '岗位方向偏差较大，需要确认转岗意愿。', '审美与表达不错，但设计方法论仍需补强。', '{"hiringSuggestion":"HOLD","strengths":["表达自然","学习意愿强"],"risks":["设计实战案例偏少"],"nextStep":"补充作品集后复核"}', '2026-06-26 20:40:00', '2026-06-26 20:40:00'),
(14006, 10019, 7004, 82, 88, 85, '风险可控，需确认业务复杂度经历。', '具备HR协同潜力，可推进Offer。', '{"hiringSuggestion":"HIRE","strengths":["沟通能力强","业务理解较好"],"risks":["复杂组织经验待确认"],"nextStep":"推进Offer下发"}', '2026-06-25 18:40:00', '2026-06-25 18:40:00'),
(14007, 10020, 7005, 78, 83, 81, '销售运营经验还需进一步验证。', '数据分析基础良好，适合偏运营支持岗位。', '{"hiringSuggestion":"HIRE","strengths":["数据基础好","执行力较强"],"risks":["销售运营方法论一般"],"nextStep":"安排HR终面"}', '2026-06-24 18:20:00', '2026-06-24 18:20:00'),
(14008, 10011, 7004, 80, 77, 85, '需要候选人补充分布式项目细节。', '基础能力较扎实，建议保持在面试池继续推进。', '{"hiringSuggestion":"HOLD","strengths":["后端基础扎实","学习能力好"],"risks":["项目复杂度需进一步确认"],"nextStep":"安排下一轮技术深挖"}', '2026-07-02 18:10:00', '2026-07-02 18:10:00')
ON DUPLICATE KEY UPDATE
application_id = VALUES(application_id),
interviewer_user_id = VALUES(interviewer_user_id),
technical_score = VALUES(technical_score),
communication_score = VALUES(communication_score),
potential_score = VALUES(potential_score),
risk_notes = VALUES(risk_notes),
overall_comment = VALUES(overall_comment),
ai_suggestion_json = VALUES(ai_suggestion_json),
create_time = VALUES(create_time),
update_time = VALUES(update_time);

INSERT INTO biz_offer (
  id, application_id, candidate_user_id, job_post_id, hr_user_id, status,
  offer_title, offer_content, salary_monthly, expected_onboard_date,
  approve_user_id, approve_time, issue_time, candidate_confirm_time,
  candidate_remark, remark, create_time, update_time
) VALUES
(15001, 10016, 7101, 8006, 7002, 'CANDIDATE_PENDING', '平台运维工程师 Offer', '欢迎加入云枢供应链平台运维团队，负责稳定性与发布体系建设。', 24500.00, '2026-07-20', 7001, '2026-06-27 20:00:00', '2026-06-28 09:00:00', NULL, '', '已审批待候选人确认', '2026-06-27 19:30:00', '2026-06-28 09:00:00'),
(15002, 10017, 7102, 8010, 7002, 'CANDIDATE_PENDING', '产品运营专家 Offer', '欢迎加入智链招聘云运营团队，负责职位运营与客户活跃度提升。', 19800.00, '2026-07-22', 7001, '2026-06-26 20:30:00', '2026-06-27 10:00:00', NULL, '', '待候选人回复', '2026-06-26 19:50:00', '2026-06-27 10:00:00'),
(15003, 10018, 7103, 8017, 7002, 'CANDIDATE_PENDING', 'UI设计师 Offer', '欢迎加入慧选科技设计团队，负责招聘平台视觉系统与交互优化。', 16800.00, '2026-07-25', 7001, '2026-06-26 21:00:00', '2026-06-27 09:40:00', NULL, '', '作品集补充后仍维持Offer', '2026-06-26 20:30:00', '2026-06-27 09:40:00'),
(15004, 10019, 7104, 8018, 7002, 'CANDIDATE_ACCEPTED', 'HRBP Offer', '欢迎加入智聘互联HRBP团队，负责重点业务部门招聘与人才协同。', 21500.00, '2026-07-15', 7001, '2026-06-25 19:00:00', '2026-06-25 20:00:00', '2026-06-26 09:20:00', '接受Offer，期望尽快办理入职。', '候选人已接受', '2026-06-25 18:20:00', '2026-06-26 09:20:00'),
(15005, 10020, 7105, 8020, 7002, 'CANDIDATE_ACCEPTED', '销售运营专员 Offer', '欢迎加入云聘科技销售运营团队，负责线索转化与交付协同。', 15800.00, '2026-07-18', 7001, '2026-06-24 18:40:00', '2026-06-24 19:10:00', '2026-06-25 10:10:00', '接受Offer，可配合提前入职。', '候选人已接受', '2026-06-24 18:00:00', '2026-06-25 10:10:00')
ON DUPLICATE KEY UPDATE
application_id = VALUES(application_id),
candidate_user_id = VALUES(candidate_user_id),
job_post_id = VALUES(job_post_id),
hr_user_id = VALUES(hr_user_id),
status = VALUES(status),
offer_title = VALUES(offer_title),
offer_content = VALUES(offer_content),
salary_monthly = VALUES(salary_monthly),
expected_onboard_date = VALUES(expected_onboard_date),
approve_user_id = VALUES(approve_user_id),
approve_time = VALUES(approve_time),
issue_time = VALUES(issue_time),
candidate_confirm_time = VALUES(candidate_confirm_time),
candidate_remark = VALUES(candidate_remark),
remark = VALUES(remark),
create_time = VALUES(create_time),
update_time = VALUES(update_time);

INSERT INTO biz_onboarding_profile (
  id, offer_id, candidate_user_id, status, real_name, phone, email, id_card_no,
  bank_account_name, bank_account_no, bank_name, emergency_contact_name, emergency_contact_phone,
  education_proof_url, identity_card_front_url, identity_card_back_url, address, submit_time,
  verify_user_id, verify_time, reject_reason, remark, create_time, update_time
) VALUES
(16001, 15004, 7104, 'VERIFIED', '望舒', '13920000004', 'wangshu04@demo.local', '420111199811126428', '望舒', '6222020202020202011', '招商银行武汉徐东支行', '王先生', '13877770001', '/uploads/onboarding/edu_16001.png', '/uploads/onboarding/id_front_16001.png', '/uploads/onboarding/id_back_16001.png', '湖北省武汉市武昌区和平大道88号', '2026-06-26 13:00:00', 7002, '2026-06-27 10:30:00', '', '资料齐全，已审核通过', '2026-06-26 09:30:00', '2026-06-27 10:30:00'),
(16002, 15005, 7105, 'VERIFIED', '鹿遥', '13920000005', 'luyao05@demo.local', '320104199710083216', '鹿遥', '6225888888888888055', '中国银行上海静安支行', '李女士', '13877770002', '/uploads/onboarding/edu_16002.png', '/uploads/onboarding/id_front_16002.png', '/uploads/onboarding/id_back_16002.png', '上海市静安区万荣路128号', '2026-06-25 13:40:00', 7002, '2026-06-26 11:10:00', '', '已完成入职资料审核', '2026-06-25 10:20:00', '2026-06-26 11:10:00')
ON DUPLICATE KEY UPDATE
offer_id = VALUES(offer_id),
candidate_user_id = VALUES(candidate_user_id),
status = VALUES(status),
real_name = VALUES(real_name),
phone = VALUES(phone),
email = VALUES(email),
id_card_no = VALUES(id_card_no),
bank_account_name = VALUES(bank_account_name),
bank_account_no = VALUES(bank_account_no),
bank_name = VALUES(bank_name),
emergency_contact_name = VALUES(emergency_contact_name),
emergency_contact_phone = VALUES(emergency_contact_phone),
education_proof_url = VALUES(education_proof_url),
identity_card_front_url = VALUES(identity_card_front_url),
identity_card_back_url = VALUES(identity_card_back_url),
address = VALUES(address),
submit_time = VALUES(submit_time),
verify_user_id = VALUES(verify_user_id),
verify_time = VALUES(verify_time),
reject_reason = VALUES(reject_reason),
remark = VALUES(remark),
create_time = VALUES(create_time),
update_time = VALUES(update_time);
