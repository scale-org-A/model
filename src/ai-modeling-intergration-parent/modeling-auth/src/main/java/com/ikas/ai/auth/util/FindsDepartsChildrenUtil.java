package com.ikas.ai.auth.util;

import cn.hutool.core.util.ObjectUtil;
import com.ikas.ai.auth.model.vo.SysDepartTreeVO;
import com.ikas.ai.common.model.SysDepart;
import com.ikas.ai.auth.model.vo.DepartIdModel;
import com.ikas.ai.common.utils.CollectionUtil;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

/**
 * <P>
 * 对应部门的表,处理并查找树级数据
 * <P>
 * @Author: dbh
 */
@SuppressWarnings("all")
public class FindsDepartsChildrenUtil {

    /**
     * queryTreeList的子方法  ---递归查询
     * 该方法是s将SysDepart类型的list集合转换成SysDepartTreeModel类型的集合
     */
    public static List<SysDepartTreeVO> wrapTreeDataToTreeList(List<SysDepart> recordList) {
    	List<DepartIdModel> idList = new ArrayList<>();
        List<SysDepartTreeVO> records = recordList.stream().map(depart ->  SysDepartTreeVO.builder().build().setSysDepartTreeModel(depart)).collect(Collectors.toList());
        List<SysDepartTreeVO> tree = findChildren(records, idList);
        setEmptyChildrenAsNull(tree);
        return tree;
    }

    /**
     * 获取 DepartIdModel
     * @param recordList
     * @return
     */
    public static List<DepartIdModel> wrapTreeDataToDepartIdTreeList(List<SysDepart> recordList) {
        List<DepartIdModel> idList = new ArrayList<>();
        List<SysDepartTreeVO> records = new ArrayList<>();
        for (int i = 0; i < recordList.size(); i++) {
            SysDepart depart = recordList.get(i);
            records.add(SysDepartTreeVO.builder().build().setSysDepartTreeModel(depart));
        }
        findChildren(records, idList);
        return idList;
    }

    /**
     * queryTreeList的子方法 ====2=====
     * 该方法是找到并封装顶级父类的节点到TreeList集合
     */
    private static List<SysDepartTreeVO> findChildren(List<SysDepartTreeVO> recordList, List<DepartIdModel> departIdList) {
        List<SysDepartTreeVO> treeList = new ArrayList<>();
        for (int i = 0; i < recordList.size(); i++) {
            SysDepartTreeVO branch = recordList.get(i);
            if (ObjectUtil.isNull(branch.getParentId()) || 0 == branch.getParentId().intValue()) {
                treeList.add(branch);
                DepartIdModel departIdModel = DepartIdModel.builder().build().convert(branch);
                departIdList.add(departIdModel);
            }
        }
        getGrandChildren(treeList,recordList,departIdList);
        return treeList;
    }

    /**
     * queryTreeList的子方法====3====
     *该方法是找到顶级父类下的所有子节点集合并封装到TreeList集合
     */
    private static void getGrandChildren(List<SysDepartTreeVO> treeList, List<SysDepartTreeVO> recordList, List<DepartIdModel> idList) {
        for (int i = 0; i < treeList.size(); i++) {
            SysDepartTreeVO model = treeList.get(i);
            DepartIdModel idModel = idList.get(i);
            for (int t = 0; t < recordList.size(); t++) {
                SysDepartTreeVO m = recordList.get(t);
                if (m.getParentId()!=null && m.getParentId().equals(model.getId())) {
                    List<SysDepartTreeVO> children = model.getChildren();
                    children = children != null ? children : new ArrayList<>();
                    children.add(m);
                    model.setChildren(children);

                    DepartIdModel dim = DepartIdModel.builder().build().convert(m);
                    List<DepartIdModel> modelChildren = idModel.getChildren();
                    modelChildren = modelChildren != null ? modelChildren : new ArrayList<>();
                    modelChildren.add(dim);
                    idModel.setChildren(modelChildren);
                }
            }
            SysDepartTreeVO sysDepartTreeVO = treeList.get(i);
            if(sysDepartTreeVO.getChildren() != null) {
                getGrandChildren(sysDepartTreeVO.getChildren(), recordList, idList.get(i).getChildren());
            }
        }
    }
    

    /**
     * queryTreeList的子方法 ====4====
     * 该方法是将子节点为空的List集合设置为Null值
     */
    private static void setEmptyChildrenAsNull(List<SysDepartTreeVO> treeList) {

        for (int i = 0; i < treeList.size(); i++) {
            SysDepartTreeVO model = treeList.get(i);
            if (CollectionUtil.isEmpty(model.getChildren())) {
                model.setChildren(null);
                model.setLeaf(true);
            }else{
                setEmptyChildrenAsNull(model.getChildren());
                model.setLeaf(false);
            }
        }
    }
}
