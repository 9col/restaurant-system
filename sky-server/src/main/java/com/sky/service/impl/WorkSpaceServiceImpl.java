package com.sky.service.impl;

import com.sky.entity.Orders;
import com.sky.mapper.OrderMapper;
import com.sky.mapper.UserMapper;
import com.sky.service.WorkSpaceService;
import com.sky.vo.BusinessDataVO;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.HashMap;
import java.util.Map;

@Service
public class WorkSpaceServiceImpl implements WorkSpaceService {
    @Autowired
    private UserMapper userMapper;
    @Autowired
    private OrderMapper orderMapper;
    /**
     * 查询今日运营数据
     * @return
     */
    @Override
    public BusinessDataVO getBusinessData() {
        LocalDate time = LocalDate.now();
        LocalDateTime beginTime = LocalDateTime.of(time, LocalTime.MIN);
        LocalDateTime endTime = LocalDateTime.of(time, LocalTime.MAX);
        //新增用户数
        Map map = new HashMap();
        map.put("beginTime",beginTime);
        map.put("endTime",endTime);
        Integer newUserCount = userMapper.countByMap(map);

        //今日营业额
        Map map2 = new HashMap();
        map2.put("begin",beginTime);
        map2.put("end",endTime);
        map2.put("status", Orders.COMPLETED);
        Double amountCount = orderMapper.sumByMap(map2);
        if (amountCount==null){
            amountCount=0.0;
        }
        //今日订单完成率
        Map map3 = new HashMap();
        map3.put("begin",beginTime);
        map3.put("end",endTime);
        map3.put("status",Orders.COMPLETED);
        Integer completedOrder = orderMapper.getNumberByMap(map3);//今日已完成订单数
        Integer totalOrder = orderMapper.getNumberByMap(map);//今日订单数
        Double orderCompletionRate = 0.0;
        Double unitPrice = 0.0;
        if (totalOrder !=0){
            orderCompletionRate = completedOrder.doubleValue()/totalOrder;
            //平均单价 = 今日营业额/今日订单数
            unitPrice =amountCount/totalOrder;
        }
        //有效订单数 = 已完成订单数
        return BusinessDataVO.builder()
                .orderCompletionRate(orderCompletionRate)
                .newUsers(newUserCount)
                .turnover(amountCount)
                .unitPrice(unitPrice)
                .validOrderCount(completedOrder)
                .build();
    }
}
