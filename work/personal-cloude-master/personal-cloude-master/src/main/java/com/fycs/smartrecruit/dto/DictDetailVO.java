package com.fycs.smartrecruit.dto;

import com.fycs.smartrecruit.entity.SysDict;
import lombok.Data;

import java.time.LocalDateTime;
import java.util.List;

@Data
public class DictDetailVO {

    private Long id;
    private String dictType;
    private String dictCode;
    private String dictLabel;
    private Integer sortNo;
    private Integer enabled;
    private String remark;
    private LocalDateTime createTime;
    private LocalDateTime updateTime;
    private List<SysDict> items;
}
