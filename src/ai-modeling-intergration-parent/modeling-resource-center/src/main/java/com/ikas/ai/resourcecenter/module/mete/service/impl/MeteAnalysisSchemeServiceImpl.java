package com.ikas.ai.resourcecenter.module.mete.service.impl;

import cn.hutool.core.lang.Assert;
import cn.hutool.core.util.StrUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.ikas.ai.common.model.base.KeyValue;
import com.ikas.ai.common.utils.StringUtil;
import com.ikas.ai.exception.BusinessException;
import com.ikas.ai.resourcecenter.module.mete.dao.MeteAnalysisSchemeDao;
import com.ikas.ai.resourcecenter.module.mete.dao.PlantStationPointDao;
import com.ikas.ai.resourcecenter.module.mete.model.MeteAnalysisScheme;
import com.ikas.ai.resourcecenter.module.mete.model.dto.FolderDTO;
import com.ikas.ai.resourcecenter.module.mete.model.dto.MeteAnalysisSchemeDTO;
import com.ikas.ai.resourcecenter.module.mete.model.dto.TreeNodeDTO;
import com.ikas.ai.resourcecenter.module.mete.model.vo.MeteAnalysisSchemeVO;
import com.ikas.ai.resourcecenter.module.mete.service.MeteAnalysisSchemeService;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import javax.annotation.Resource;
import java.io.Serializable;
import java.util.*;
import java.util.stream.Collectors;

/**
 * 测点对比分析方案表(MeteAnalysisScheme)表服务实现类
 *
 * @author makejava
 * @since 2024-06-12 14:14:56
 */
@SuppressWarnings("all")
@Service("meteAnalysisSchemeService")
public class MeteAnalysisSchemeServiceImpl extends ServiceImpl<MeteAnalysisSchemeDao, MeteAnalysisScheme> implements MeteAnalysisSchemeService {

    @Resource
    private MeteAnalysisSchemeDao meteAnalysisSchemeDao;
    @Resource
    private PlantStationPointDao plantStationPointDao;

    @Override
    public List<TreeNodeDTO> selectAll(MeteAnalysisScheme meteAnalysisScheme) {
        // 1. 查询符合条件的全部节点（按sort_order排序）
        LambdaQueryWrapper<MeteAnalysisScheme> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(MeteAnalysisScheme::getPlantStationId, meteAnalysisScheme.getPlantStationId())
                .eq(MeteAnalysisScheme::getTenantId, meteAnalysisScheme.getTenantId())
                .like(StringUtil.isNotBlank(meteAnalysisScheme.getName()),
                        MeteAnalysisScheme::getName, meteAnalysisScheme.getName())
                .orderByAsc(MeteAnalysisScheme::getSortOrder); // 新增排序

        List<MeteAnalysisScheme> allNodes = meteAnalysisSchemeDao.selectList(queryWrapper);
        // 2. 构建树形结构
        Map<Long, TreeNodeDTO> nodeMap = new LinkedHashMap<>(); // 保持插入顺序
        List<TreeNodeDTO> rootNodes = new ArrayList<>();
        allNodes.forEach(node -> {
            TreeNodeDTO dto = new TreeNodeDTO();
            BeanUtils.copyProperties(node, dto); // 自动拷贝同名属性
            dto.setId(node.getId());
            dto.setChildren(node.getNodeType() == 0 ? new ArrayList<>() : null);
            nodeMap.put(node.getId(), dto);
        });

        // 第二遍：建立父子关系并排序
        allNodes.forEach(node -> {
            TreeNodeDTO currentDto = nodeMap.get(node.getId());
            if (node.getParentId() == 0L) {
                rootNodes.add(currentDto);
            } else {
                TreeNodeDTO parentDto = nodeMap.get(node.getParentId());
                if (parentDto != null && parentDto.getChildren() != null) {
                    parentDto.getChildren().add(currentDto);
                }
            }
        });
        // 3. 对每层节点按sortOrder排序
        sortTreeNodes(rootNodes);
        return rootNodes;
    }

    /**
     * 递归排序树节点
     */
    private void sortTreeNodes(List<TreeNodeDTO> nodes) {
        if (nodes == null) return;

        // 当前层排序
        nodes.sort(Comparator.comparingInt(TreeNodeDTO::getSortOrder));

        // 递归排序子节点
        nodes.forEach(node -> {
            if (node.getChildren() != null) {
                sortTreeNodes(node.getChildren());
            }
        });
    }

    @Override
    public MeteAnalysisSchemeVO selectInfoById(Serializable id) {
        MeteAnalysisScheme analysisScheme = getById(id);
        Assert.notNull(analysisScheme, "记录不存在");
        Assert.isTrue(analysisScheme.getNodeType() == 1, "只能查询对比方案详情");

        MeteAnalysisSchemeVO schemeVO = new MeteAnalysisSchemeVO();
        BeanUtils.copyProperties(analysisScheme, schemeVO);

        // 处理X轴数据
        List<KeyValue> columnXList = Optional.ofNullable(analysisScheme.getColumnX())
                .filter(StrUtil::isNotBlank)
                .map(columnX -> Arrays.stream(columnX.split(","))
                        .map(Long::valueOf)
                        .map(plantStationPointDao::selectById)
                        .filter(Objects::nonNull)
                        .map(p -> new KeyValue(p.getId(), p.getName()))
                        .collect(Collectors.toList()))
                .orElseGet(ArrayList::new);

        // 处理Y轴数据
        List<KeyValue> columnYList = Optional.ofNullable(analysisScheme.getColumnY())
                .filter(StrUtil::isNotBlank)
                .map(columnY -> Arrays.stream(columnY.split(","))
                        .map(Long::valueOf)
                        .map(plantStationPointDao::selectById)
                        .filter(Objects::nonNull)
                        .map(p -> new KeyValue(p.getId(), p.getName()))
                        .collect(Collectors.toList()))
                .orElseGet(ArrayList::new);

        schemeVO.setColumnXList(columnXList);
        schemeVO.setColumnYList(columnYList);
        schemeVO.setAnalysisType(Optional.ofNullable(analysisScheme.getAnalysisType()).orElse(0));
        return schemeVO;
    }

    @Override
    public Long insertInfo(MeteAnalysisSchemeDTO meteAnalysisSchemeDTO) {
        // 1. 参数校验
        Assert.notNull(meteAnalysisSchemeDTO.getParentId(), "父节点不能为空");
        // 2. 构建实体
        MeteAnalysisScheme scheme = MeteAnalysisScheme.builder()
                .name(meteAnalysisSchemeDTO.getName())
                .plantStationId(meteAnalysisSchemeDTO.getPlantStationId())
                .parentId(meteAnalysisSchemeDTO.getParentId())
                .nodeType(1) // 固定为方案类型
                .columnX(String.join(",", meteAnalysisSchemeDTO.getColumnX()))
                .columnY(String.join(",", meteAnalysisSchemeDTO.getColumnY()))
                .analysisType(meteAnalysisSchemeDTO.getAnalysisType())
                .sortOrder(getNextSortOrder(meteAnalysisSchemeDTO.getParentId())) // 自动设置排序值
                .build();
        // 3. 校验父节点
        validateParentFolder(scheme.getParentId());
        // 4. 保存数据
        meteAnalysisSchemeDao.insert(scheme);
        // 5. 更新路径
        updateNodePath(scheme);
        return scheme.getId();
    }

    /**
     * 获取同级节点的下一个排序值
     *
     * @param parentId 父节点ID
     * @return 新的排序值（当前最大值 + 10，默认从0开始）
     */
    private Integer getNextSortOrder(Long parentId) {
        return Optional.ofNullable(
                        meteAnalysisSchemeDao.selectOne(
                                new LambdaQueryWrapper<MeteAnalysisScheme>()
                                        .select(MeteAnalysisScheme::getSortOrder)
                                        .eq(MeteAnalysisScheme::getParentId, parentId)
                                        .orderByDesc(MeteAnalysisScheme::getSortOrder)
                                        .last("LIMIT 1")))
                .map(MeteAnalysisScheme::getSortOrder)
                .map(sort -> sort + 1)
                .orElse(0);
    }

    /**
     * 校验父文件夹有效性（增强版）
     */
    private void validateParentFolder(Long parentId) {
        if (parentId == 0L) return; // 允许放在根目录
        MeteAnalysisScheme parent = meteAnalysisSchemeDao.selectById(parentId);
        Assert.notNull(parent, "父文件夹不存在");
        Assert.isTrue(parent.getNodeType() == 0, "只能选择文件夹作为父节点");
        // 检查父文件夹是否被锁定
        if (Boolean.TRUE.equals(parent.getLocked())) {
            throw new BusinessException("父文件夹已被锁定，无法添加子项");
        }
    }

    @Override
    public void updateInfo(MeteAnalysisSchemeDTO meteAnalysisSchemeDTO) {
        MeteAnalysisScheme scheme = getById(meteAnalysisSchemeDTO.getId());
        Assert.notNull(scheme, "记录不存在");
        checkLockStatus(scheme);
        Assert.isTrue(scheme.getNodeType() == 1, "只能修改对比方案");
        scheme.setName(meteAnalysisSchemeDTO.getName())
                .setColumnX(String.join(",", meteAnalysisSchemeDTO.getColumnX()))
                .setColumnY(String.join(",", meteAnalysisSchemeDTO.getColumnY()))
                .setAnalysisType(meteAnalysisSchemeDTO.getAnalysisType())
                .setUpdateTime(new Date());
        meteAnalysisSchemeDao.updateById(scheme);
    }

    @Override
    public Long addFolder(FolderDTO folderDTO) {
        // 1. 参数校验
        Assert.notBlank(folderDTO.getName(), "文件夹名称不能为空");
        Assert.notNull(folderDTO.getParentId(), "父节点ID不能为空");
        // 2. 构建文件夹实体
        MeteAnalysisScheme folder = MeteAnalysisScheme.builder()
                .name(folderDTO.getName())
                .plantStationId(folderDTO.getPlantStationId())
                .parentId(folderDTO.getParentId())
                .nodeType(0) // 标记为文件夹
                .sortOrder(getNextSortOrder(folderDTO.getParentId())) // 自动设置排序值
                .columnX("0") // 文件夹不需要这些字段，设置默认值
                .columnY("0")
                .build();
        // 3. 校验父节点
        validateParentFolder(folder.getParentId());
        // 4. 保存数据
        meteAnalysisSchemeDao.insert(folder);
        // 5. 更新路径
        updateNodePath(folder);
        return folder.getId();
    }

    @Override
    public void deleteById(Long id) {
        checkLockStatusBeforeDelete(id);
        MeteAnalysisScheme node = meteAnalysisSchemeDao.selectById(id);
        Assert.notNull(node, "节点不存在");

        if (node.getNodeType() == 1) {
            // 对比方案直接删除
            meteAnalysisSchemeDao.deleteById(id);
        } else {
            // 文件夹需要检查是否为空
            checkFolderIsEmpty(id);
            meteAnalysisSchemeDao.deleteById(id);
        }
    }

    @Override
    public void lockScheme(Long id, String username) {
        MeteAnalysisScheme scheme = meteAnalysisSchemeDao.selectById(id);
        Assert.notNull(scheme, "方案不存在");
        Assert.isTrue(scheme.getNodeType() == 1, "只能锁定对比方案");
        if (!username.equals(scheme.getCreateBy())) {
            throw new BusinessException("只有创建者可以锁定方案");
        }
        scheme.setLocked(true);
        scheme.setLockedBy(username);
        meteAnalysisSchemeDao.updateById(scheme);
    }

    @Override
    public void unlockScheme(Long id, String username) {
        MeteAnalysisScheme scheme = meteAnalysisSchemeDao.selectById(id);
        Assert.notNull(scheme, "方案不存在");
        if (!username.equals(scheme.getLockedBy())) {
            throw new BusinessException("只有创建者可以解锁方案");
        }
        scheme.setLocked(false);
        scheme.setLockedBy(null);
        meteAnalysisSchemeDao.updateById(scheme);
    }

    /**
     * 移动节点（改变顺序或层级）
     *
     * @param id             被拖动的节点ID
     * @param targetParentId 目标父节点ID（0表示根）
     * @param newIndex       新的排序位置
     */
    @Transactional(rollbackFor = Exception.class)
    public void moveNode(Long id, Long targetParentId, Integer newIndex) {
        // 1. 获取被移动节点
        MeteAnalysisScheme dragNode = meteAnalysisSchemeDao.selectById(id);
        Assert.notNull(dragNode, "被移动节点不存在");

        // 2. 校验目标父节点
        if (targetParentId != 0L) {
            MeteAnalysisScheme targetParent = meteAnalysisSchemeDao.selectById(targetParentId);
            Assert.notNull(targetParent, "目标父节点不存在");
            Assert.isTrue(targetParent.getNodeType() == 0, "只能移动到文件夹下");
        }

        // 3. 获取同级的其他节点（用于重新排序）
        List<MeteAnalysisScheme> siblings = meteAnalysisSchemeDao.selectList(
                new LambdaQueryWrapper<MeteAnalysisScheme>()
                        .eq(MeteAnalysisScheme::getParentId, targetParentId)
                        .orderByAsc(MeteAnalysisScheme::getSortOrder)
        );

        // 4. 更新节点关系
        dragNode.setParentId(targetParentId);
        updateNodePath(dragNode); // 更新路径

        // 5. 重新排序（处理两种情况：跨父节点移动和同父节点排序）
        siblings.removeIf(node -> node.getId().equals(id)); // 移除旧位置（如果是同父节点移动）

        // 插入到新位置
        if (newIndex >= siblings.size()) {
            dragNode.setSortOrder(siblings.isEmpty() ? 0 : siblings.get(siblings.size() - 1).getSortOrder() + 1);
        } else {
            siblings.add(newIndex, dragNode);
            resetSortOrders(siblings); // 重新计算排序值
        }

        meteAnalysisSchemeDao.updateById(dragNode);
    }

    /**
     * 更新节点路径（递归更新子节点）
     */
    private void updateNodePath(MeteAnalysisScheme node) {
        String newPath = node.getParentId() == 0L
                ? "/" + node.getId() + "/"
                : meteAnalysisSchemeDao.selectById(node.getParentId()).getPath() + node.getId() + "/";

        node.setPath(newPath);
        meteAnalysisSchemeDao.updateById(node);

        // 递归更新子节点路径
        List<MeteAnalysisScheme> children = meteAnalysisSchemeDao.selectList(
                new LambdaQueryWrapper<MeteAnalysisScheme>()
                        .eq(MeteAnalysisScheme::getParentId, node.getId())
        );
        children.forEach(this::updateNodePath);
    }

    /**
     * 重新计算排序序号（保证连续）
     */
    private void resetSortOrders(List<MeteAnalysisScheme> nodes) {
        for (int i = 0; i < nodes.size(); i++) {
            nodes.get(i).setSortOrder(i);
            meteAnalysisSchemeDao.updateById(nodes.get(i));
        }
    }

    /**
     * 修改前的锁定检查
     */
    private void checkLockStatus(MeteAnalysisScheme scheme) {
        if (scheme.getLocked()) {
            throw new BusinessException("方案已锁定，无法修改");
        }
    }

    /**
     * 删除前的锁定检查
     */
    private void checkLockStatusBeforeDelete(Long id) {
        MeteAnalysisScheme scheme = meteAnalysisSchemeDao.selectById(id);
        if (scheme != null && scheme.getLocked()) {
            throw new BusinessException("方案已锁定，无法删除");
        }
    }

    private void checkFolderIsEmpty(Long folderId) {
        Long childCount = meteAnalysisSchemeDao.selectCount(
                new LambdaQueryWrapper<MeteAnalysisScheme>()
                        .eq(MeteAnalysisScheme::getParentId, folderId));

        if (childCount > 0) {
            throw new BusinessException("文件夹非空，无法删除");
        }
    }

    @Override
    public void copyScheme(Long id, String username) {
        MeteAnalysisScheme source = meteAnalysisSchemeDao.selectById(id);
        Assert.notNull(source, "原方案不存在");
        Assert.isTrue(source.getNodeType() == 1, "只能复制对比方案");
        // 检查锁定状态（被锁定的方案不允许复制）
//        if (Boolean.TRUE.equals(source.getLocked())) {
//            throw new BusinessException("该方案已被锁定，无法复制");
//        }
        MeteAnalysisScheme newScheme = MeteAnalysisScheme.builder()
                .name(source.getName() + "-副本")
                .plantStationId(source.getPlantStationId())
                .parentId(source.getParentId())
                .nodeType(1)
                .columnX(source.getColumnX())
                .columnY(source.getColumnY())
                .analysisType(source.getAnalysisType())
                .locked(false)
                .lockedBy(username)
                .build();
        meteAnalysisSchemeDao.insert(newScheme);
    }

    public List<TreeNodeDTO> getTree(Long plantStationId, Long tenantId) {
        List<MeteAnalysisScheme> nodes = meteAnalysisSchemeDao.selectList(
                new LambdaQueryWrapper<MeteAnalysisScheme>()
                        .eq(MeteAnalysisScheme::getPlantStationId, plantStationId)
                        .eq(MeteAnalysisScheme::getTenantId, tenantId));

        Map<Long, TreeNodeDTO> nodeMap = new HashMap<>();
        List<TreeNodeDTO> result = new ArrayList<>();
        nodes.forEach(node -> {
            TreeNodeDTO dto = new TreeNodeDTO()
                    .setId(node.getId())
                    .setName(node.getName())
                    .setType(node.getNodeType())
                    .setChildren(node.getNodeType() == 0 ? new ArrayList<>() : null);
            nodeMap.put(node.getId(), dto);
        });
        nodes.forEach(node -> {
            TreeNodeDTO dto = nodeMap.get(node.getId());
            if (node.getParentId() == 0L) {
                result.add(dto);
            } else {
                TreeNodeDTO parent = nodeMap.get(node.getParentId());
                if (parent != null && parent.getChildren() != null) {
                    parent.getChildren().add(dto);
                }
            }
        });
        return result;
    }

    private void validateParent(Long parentId) {
        if (parentId == null || parentId == 0L) return;
        MeteAnalysisScheme parent = meteAnalysisSchemeDao.selectById(parentId);
        Assert.notNull(parent, "父节点不存在");
        Assert.isTrue(parent.getNodeType() == 0, "父节点必须是文件夹");
    }
}

