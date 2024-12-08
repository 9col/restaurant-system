package com.sky.service.impl;

import com.sky.context.BaseContext;
import com.sky.entity.AddressBook;
import com.sky.mapper.AddressBookMapper;
import com.sky.result.Result;
import com.sky.service.AddressBookService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class AddressBookServiceImpl implements AddressBookService {
    @Autowired
    private AddressBookMapper addressBookMapper;
    /**
     * 新增地址
     * @param addressBook
     * @return
     */
    @Override
    public void add(AddressBook addressBook) {
        Long userId = BaseContext.getCurrentId();
        addressBook.setUserId(userId);
        addressBook.setIsDefault(0);
        addressBookMapper.add(addressBook);
    }

    /**
     * 查询默认地址
     * @return
     */
    @Override
    public AddressBook getDefault() {
        AddressBook addressBook = new AddressBook();
        addressBook.setUserId(BaseContext.getCurrentId());
        addressBook.setIsDefault(1);
        List<AddressBook> addressBooks = addressBookMapper.list(addressBook);
        AddressBook defaultBook = addressBooks.get(0);
        return defaultBook;
    }

    /**
     * 设置默认地址
     * @param addressBook
     * @return
     */
    @Override
    public void setDefault(AddressBook addressBook) {
        //将当前用户所有地址的默认地址改为0
        addressBookMapper.setAllDefault0(BaseContext.getCurrentId());

        addressBook.setIsDefault(1);
        addressBook.setUserId(BaseContext.getCurrentId());
        addressBookMapper.update(addressBook);
    }

    /**
     * 查询用户所有地址
     * @return
     */
    @Override
    public List<AddressBook> getAll() {
        AddressBook addressBook = new AddressBook();
        addressBook.setUserId(BaseContext.getCurrentId());
        List<AddressBook> list = addressBookMapper.list(addressBook);
        return list;
    }

    /**
     * 根据id查询地址
     * @param id
     * @return
     */
    @Override
    public AddressBook getById(Long id) {
        AddressBook addressBook = new AddressBook();
        addressBook.setId(id);
        List<AddressBook> list = addressBookMapper.list(addressBook);
        AddressBook book = list.get(0);
        return book;
    }
    /**
     * 根据id修改地址
     * @param addressBook
     * @return
     */
    @Override
    public void updateById(AddressBook addressBook) {
        addressBookMapper.update(addressBook);
    }
    /**
     * 根据id删除地址
     * @param id
     * @return
     */
    @Override
    public void delete(Long id) {
        addressBookMapper.delete(id);
    }

}
