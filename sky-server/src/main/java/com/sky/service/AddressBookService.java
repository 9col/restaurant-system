package com.sky.service;

import com.sky.entity.AddressBook;

import java.util.List;


public interface AddressBookService {
    /**
     * 新增地址
     * @param addressBook
     * @return
     */
    void add(AddressBook addressBook);

    /**
     * 查询默认地址
     * @return
     */
    AddressBook getDefault();

    /**
     * 设置默认地址
     * @param addressBook
     * @return
     */
    void setDefault(AddressBook addressBook);

    /**
     * 查询用户所有地址
     * @return
     */
    List<AddressBook> getAll();

    /**
     * 根据id查询地址
     * @param id
     * @return
     */
    AddressBook getById(Long id);
    /**
     * 根据id修改地址
     * @param addressBook
     * @return
     */
    void updateById(AddressBook addressBook);

    /**
     * 根据id删除地址
     * @param id
     * @return
     */
    void delete(Long id);
}
