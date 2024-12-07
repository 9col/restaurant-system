package com.sky.service;

import com.sky.entity.AddressBook;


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
     * @param id
     * @return
     */
    void setDefault(AddressBook addressBook);
}
