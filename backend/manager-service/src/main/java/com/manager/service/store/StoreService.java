package com.manager.service.store;

import com.manager.service.dto.PageDTO;
import com.manager.service.dto.StoreDTO;
import com.manager.service.dto.StoreQueryDTO;

import java.util.List;
import java.util.Optional;

/**
 * 门店服务接口
 */
public interface StoreService {

    /**
     * 获取所有门店列表
     *
     * @return 门店列表
     */
    List<StoreDTO> getAllStores();

    /**
     * 根据ID获取门店详情
     *
     * @param id 门店ID
     * @return 门店信息
     */
    Optional<StoreDTO> getStoreById(Long id);

    /**
     * 根据状态获取门店列表
     *
     * @param status 门店状态
     * @return 门店列表
     */
    List<StoreDTO> getStoresByStatus(Integer status);

    /**
     * 门店分页查询
     *
     * @param queryDTO 查询条件
     * @return 分页结果
     */
    PageDTO<StoreDTO> queryStoresPage(StoreQueryDTO queryDTO);

    /**
     * 门店搜索（关键字搜索）
     *
     * @param keyword 搜索关键字（门店名称/编码/地址）
     * @return 门店列表
     */
    List<StoreDTO> searchStores(String keyword);

    /**
     * 根据区域获取门店列表
     *
     * @param region 区域名称
     * @return 门店列表
     */
    List<StoreDTO> getStoresByRegion(String region);

    /**
     * 获取所有区域列表
     *
     * @return 区域列表
     */
    List<String> getAllRegions();

    /**
     * 根据门店ID列表获取门店信息
     *
     * @param ids 门店ID列表
     * @return 门店列表
     */
    List<StoreDTO> getStoresByIds(List<Long> ids);

    /**
     * 获取门店数量
     *
     * @return 门店总数
     */
    long getStoreCount();

    /**
     * 获取营业中的门店数量
     *
     * @return 营业中门店数
     */
    long getActiveStoreCount();
}
