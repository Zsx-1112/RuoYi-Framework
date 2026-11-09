# Workflow signType / reject semantics (test matrix)

Manual regression checklist for `ruoyi-workflow` + Vue workflow views.

## signType (node JSON: `signType`)

| Mode         | Graph engine                | Expected                                                             |
|--------------|-----------------------------|----------------------------------------------------------------------|
| omit / `all` | Others pending on same node | Advance only when no pending left                                    |
| `any`        | Others pending on same node | Pending on same node cancelled after one approval; instance advances |

## Reject (complete with approved=false)

| Scenario         | Instance status                           | wf_instance row                          |
|------------------|-------------------------------------------|------------------------------------------|
| Reject from task | Rejected (terminal), archived to historic | Removed from `wf_instance` after archive |

## Delegate (`wf_user_delegate`)

| Scenario          | Task assignee                                                                |
|-------------------|------------------------------------------------------------------------------|
| Delegation active | New tasks created on `createPendingTasksForNode` resolve to `delegate_to_id` |

## Internal start (`/instance/startInner`)

| Call path                 | `from-source` header                                     |
|---------------------------|----------------------------------------------------------|
| Via API gateway (browser) | Stripped; cannot spoof inner                             |
| Service-to-service Feign  | Must send inner (direct to service, not through gateway) |
