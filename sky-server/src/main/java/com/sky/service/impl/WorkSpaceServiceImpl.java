package com.sky.service.impl;

import com.sky.constant.StatusConstant;
import com.sky.entity.Orders;
import com.sky.mapper.DishMapper;
import com.sky.mapper.OrderMapper;
import com.sky.mapper.SetmealMapper;
import com.sky.mapper.UserMapper;
import com.sky.service.WorkSpaceService;
import com.sky.vo.BusinessDataVO;
import com.sky.vo.DishOverViewVO;
import com.sky.vo.OrderOverViewVO;
import com.sky.vo.SetmealOverViewVO;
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
    @Autowired
    private SetmealMapper setmealMapper;
    @Autowired
    private DishMapper dishMapper;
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
            unitPrice = amountCount/totalOrder;
            unitPrice = Math.round(unitPrice * 10.0) / 10.0;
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
    /**
     * 查询订单管理数据
     *
     * @return
     */
    public OrderOverViewVO getOrderOverView() {
        Map map = new HashMap();
        map.put("begin", LocalDateTime.now().with(LocalTime.MIN));
        map.put("status", Orders.TO_BE_CONFIRMED);

        //待接单
        Integer waitingOrders = orderMapper.countByMap(map);

        //待派送
        map.put("status", Orders.CONFIRMED);
        Integer deliveredOrders = orderMapper.countByMap(map);

        //已完成
        map.put("status", Orders.COMPLETED);
        Integer completedOrders = orderMapper.countByMap(map);

        //已取消
        map.put("status", Orders.CANCELLED);
        Integer cancelledOrders = orderMapper.countByMap(map);

        //全部订单
        map.put("status", null);
        Integer allOrders = orderMapper.countByMap(map);

        return OrderOverViewVO.builder()
                .waitingOrders(waitingOrders)
                .deliveredOrders(deliveredOrders)
                .completedOrders(completedOrders)
                .cancelledOrders(cancelledOrders)
                .allOrders(allOrders)
                .build();
    }

    /**
     * 查询菜品总览
     *
     * @return
     */
    public DishOverViewVO getDishOverView() {
        Map map = new HashMap();
        map.put("status", StatusConstant.ENABLE);
        Integer sold = dishMapper.countByMap(map);

        map.put("status", StatusConstant.DISABLE);
        Integer discontinued = dishMapper.countByMap(map);

        return DishOverViewVO.builder()
                .sold(sold)
                .discontinued(discontinued)
                .build();
    }

    /**
     * 查询套餐总览
     *
     * @return
     */
    public SetmealOverViewVO getSetmealOverView() {
        Map map = new HashMap();
        map.put("status", StatusConstant.ENABLE);
        Integer sold = setmealMapper.countByMap(map);

        map.put("status", StatusConstant.DISABLE);
        Integer discontinued = setmealMapper.countByMap(map);

        return SetmealOverViewVO.builder()
                .sold(sold)
                .discontinued(discontinued)
                .build();
    }
}
