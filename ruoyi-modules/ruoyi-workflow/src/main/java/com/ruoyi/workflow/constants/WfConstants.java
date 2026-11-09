package com.ruoyi.workflow.constants;

/**
 * Workflow status constants
 *
 * @author ruoyi
 */
public final class WfConstants {
    public static final String INSTANCE_RUNNING = "0";
    public static final String INSTANCE_APPROVED = "1";
    public static final String INSTANCE_REJECTED = "2";
    public static final String INSTANCE_CANCELLED = "3";

    public static final String TASK_PENDING = "0";
    public static final String TASK_APPROVED = "1";
    public static final String TASK_REJECTED = "2";
    public static final String TASK_CANCELLED = "3";
    public static final String TASK_RETURNED = "4";

    public static final String TASK_TYPE_NORMAL = "NORMAL";
    public static final String TASK_TYPE_TRANSFER = "TRANSFER";
    public static final String TASK_TYPE_ADD_SIGN = "ADD_SIGN";
    public static final String TASK_TYPE_RECHECK = "RECHECK";

    public static final String TASK_OP_TRANSFER = "TRANSFER";
    public static final String TASK_OP_ADD_SIGN = "ADD_SIGN";
    public static final String TASK_OP_REJECT_BACK = "REJECT_BACK";
    public static final String TASK_OP_DELEGATE_ASSIGN = "DELEGATE_ASSIGN";

    /**
     * 委托配置启用/禁用。
     */
    public static final String DELEGATE_ENABLED = "1";
    public static final String DELEGATE_DISABLED = "0";

    /**
     * 审批意见最大长度，与 wf_task.comment / wf_task_ext.comment 列宽（varchar(500)）保持一致。
     */
    public static final int MAX_COMMENT_LENGTH = 500;

    /**
     * Draft version, editable and not visible in start portal.
     */
    public static final String DEF_DRAFT = "1";
    /**
     * Published version, visible in start portal and used for new instances.
     */
    public static final String DEF_PUBLISHED = "0";
    /**
     * Archived version, historical record only.
     */
    public static final String DEF_ARCHIVED = "2";

    /**
     * Compatible aliases for legacy code.
     */
    public static final String DEF_NORMAL = DEF_PUBLISHED;
    public static final String DEF_DISABLED = DEF_DRAFT;

    /**
     * JSON linear graph engine (default).
     */
    public static final String ENGINE_LINEAR = "LINEAR";
    /**
     * Flowable BPMN 2.0 engine.
     */
    public static final String ENGINE_BPMN = "BPMN";

    private WfConstants() {
    }
}
