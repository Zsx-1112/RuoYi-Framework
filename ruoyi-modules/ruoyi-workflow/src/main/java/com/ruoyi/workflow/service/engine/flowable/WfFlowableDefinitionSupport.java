package com.ruoyi.workflow.service.engine.flowable;

import org.flowable.engine.RepositoryService;
import org.flowable.engine.repository.Deployment;
import org.flowable.engine.repository.ProcessDefinition;
import org.springframework.stereotype.Component;
import com.ruoyi.common.core.exception.ServiceException;
import com.ruoyi.common.core.utils.StringUtils;
import com.ruoyi.workflow.domain.WfDefinition;
import com.ruoyi.workflow.engine.WfBpmnContentValidator;

/**
 * Deploys BPMN definitions to Flowable on publish/start.
 */
@Component
public class WfFlowableDefinitionSupport {

    private final RepositoryService repositoryService;

    public WfFlowableDefinitionSupport(RepositoryService repositoryService) {
        this.repositoryService = repositoryService;
    }

    public void validateContent(String content) {
        WfBpmnContentValidator.validate(content);
    }

    public ProcessDefinition ensureDeployed(WfDefinition definition) {
        if (definition == null) {
            throw new ServiceException("Process definition missing");
        }
        validateContent(definition.getContent());
        String resourceName = definition.getDefKey() + ".bpmn20.xml";
        ProcessDefinition existing = repositoryService.createProcessDefinitionQuery()
                .processDefinitionKey(definition.getDefKey())
                .latestVersion()
                .singleResult();
        if (existing != null && definition.getVersion() != null
                && existing.getVersion() >= definition.getVersion()) {
            return existing;
        }
        Deployment deployment = repositoryService.createDeployment()
                .name(definition.getDefKey() + "-v" + definition.getVersion())
                .key(definition.getDefKey())
                .addString(resourceName, definition.getContent())
                .deploy();
        ProcessDefinition deployed = repositoryService.createProcessDefinitionQuery()
                .deploymentId(deployment.getId())
                .singleResult();
        if (deployed == null) {
            throw new ServiceException("Flowable deployment failed for defKey: " + definition.getDefKey());
        }
        return deployed;
    }

    public void deployOnPublish(WfDefinition definition) {
        if (definition == null || StringUtils.isEmpty(definition.getContent())) {
            throw new ServiceException("BPMN content is required");
        }
        ensureDeployed(definition);
    }
}
