package com.ldl.springboottest.repository;

import com.ldl.springboottest.entity.AfterSale;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface AfterSaleRepository extends JpaRepository<AfterSale, Integer> {
    
    List<AfterSale> findByorderDetailId(Integer orderDetailId);
    
    List<AfterSale> findByorderOnumber(String orderOnumber);
    
    List<AfterSale> findByuserUnumber(String userUnumber);
    
    List<AfterSale> findBystoreName(String storeName);
    
    List<AfterSale> findByafterSaleStatus(String afterSaleStatus);
    
    List<AfterSale> findByuserUnumberAndAfterSaleStatus(String userUnumber, String afterSaleStatus);
    
    List<AfterSale> findBystoreNameAndAfterSaleStatus(String storeName, String afterSaleStatus);
}
