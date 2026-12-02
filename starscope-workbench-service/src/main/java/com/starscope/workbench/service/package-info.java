/**
 * 任务生命周期、会话持久化、知识库检索、报告导出。
 *
 * <p>知识库注意：AgentScope 2.0 的 {@code Knowledge} / {@code KnowledgeRetrievalTools} /
 * {@code RAGMode} 均标记为 {@code @Deprecated(forRemoval = true)}，且没有 Milvus 专用扩展。
 * 因此 Milvus 检索必须经本层的防腐接口接入，不直接依赖废弃 API。
 */
package com.starscope.workbench.service;
