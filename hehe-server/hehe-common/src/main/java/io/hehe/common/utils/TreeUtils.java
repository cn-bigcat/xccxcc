package io.hehe.common.utils;

import io.hehe.common.validator.AssertUtils;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * 树形结构工具：将平铺的节点列表组装为父子嵌套结构（如菜单、部门）。
 *
 * @author xiaoc
 */
public final class TreeUtils {

    private TreeUtils() {
    }

    /**
     * 以指定节点为根构建树。
     *
     * @param nodes 平铺节点列表
     * @param pid   根节点的上级ID
     * @param <T>   节点类型
     * @return pid 直接子节点组成的树列表
     */
    public static <T extends TreeNode<T>> List<T> build(List<T> nodes, Long pid) {
        AssertUtils.isNull(pid, "pid");

        Map<Long, List<T>> childrenByPid = indexByPid(nodes);
        // 重置每个节点的子列表，避免重复组装时残留旧引用
        nodes.forEach(node -> node.setChildren(childrenByPid.getOrDefault(node.getId(), new ArrayList<>())));
        return childrenByPid.getOrDefault(pid, new ArrayList<>());
    }

    /**
     * 自动识别根节点（上级不存在或指向自身的节点）构建森林。
     *
     * @param nodes 平铺节点列表
     * @param <T>   节点类型
     * @return 根节点组成的树列表
     */
    public static <T extends TreeNode<T>> List<T> build(List<T> nodes) {
        Map<Long, T> nodeById = new LinkedHashMap<>(nodes.size());
        for (T node : nodes) {
            nodeById.put(node.getId(), node);
        }

        // 每个节点的子列表统一来自 pid 分组，保证每个子节点只挂载一次
        Map<Long, List<T>> childrenByPid = indexByPid(nodes);
        nodes.forEach(node -> node.setChildren(childrenByPid.getOrDefault(node.getId(), new ArrayList<>())));

        List<T> roots = new ArrayList<>();
        for (T node : nodes) {
            T parent = nodeById.get(node.getPid());
            if (parent == null || parent.getId().equals(node.getId())) {
                // 上级不存在或指向自身：根节点
                roots.add(node);
            }
        }
        return roots;
    }

    /**
     * 按上级ID对节点分组。
     */
    private static <T extends TreeNode<T>> Map<Long, List<T>> indexByPid(List<T> nodes) {
        Map<Long, List<T>> childrenByPid = new LinkedHashMap<>(nodes.size());
        for (T node : nodes) {
            childrenByPid.computeIfAbsent(node.getPid(), key -> new ArrayList<>()).add(node);
        }
        return childrenByPid;
    }
}
