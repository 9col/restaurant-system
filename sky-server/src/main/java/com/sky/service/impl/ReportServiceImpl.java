package com.sky.service.impl;

import com.sky.entity.Orders;
import com.sky.mapper.OrderMapper;
import com.sky.mapper.UserMapper;
import com.sky.service.ReportService;
import com.sky.vo.TurnoverReportVO;
import com.sky.vo.UserReportVO;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
public class ReportServiceImpl implements ReportService {
    @Autowired
    private OrderMapper orderMapper;

    @Autowired
    private UserMapper userMapper;
    /**
     * 营业额统计
     * @param begin
     * @param end
     * @return
     */
    @Override
    public TurnoverReportVO turnoverStatistics(LocalDate begin, LocalDate end) {
        //new一个存放日期的集合
        List<LocalDate> dateList = new ArrayList<>();
        //从begin到end每天的日期添加到集合
        dateList.add(begin);
        while (!begin.equals(end)){
            begin=begin.plusDays(1);
            dateList.add(begin);
        }
        //将集合元素取出并以逗号分隔
        String string = StringUtils.join(dateList, ",");

        //根据日期查询当天的营业额
        List<Double> turnoverList = new ArrayList<>();
        for (LocalDate date : dateList) {
            LocalDateTime endTime = LocalDateTime.of(date, LocalTime.MAX);
            LocalDateTime beginTime = LocalDateTime.of(date, LocalTime.MIN);
            //select sum(amount) from orders where order_time > beginTime and end_time < endTime and status = 5
            Map map = new HashMap();
            map.put("begin",beginTime);
            map.put("end",endTime);
            map.put("status", Orders.COMPLETED);
            Double turnover = orderMapper.sumByMap(map);
            //如果为空则返回0.0
            turnover = turnover == null ? 0.0 : turnover;
            turnoverList.add(turnover);
        }
        return TurnoverReportVO
                .builder()
                .turnoverList(StringUtils.join(turnoverList,","))
                .dateList(string)
                .build();
    }

    /**
     *  //日期，以逗号分隔，例如：2022-10-01,2022-10-02,2022-10-03
     *     private String dateList;
     *
     *     //用户总量，以逗号分隔，例如：200,210,220
     *     private String totalUserList;
     *
     *     //新增用户，以逗号分隔，例如：20,21,10
     *     private String newUserList;
     * @param begin
     * @param end
     * @return
     */
    @Override
    public UserReportVO userReport(LocalDate begin, LocalDate end) {
        //添加第一个参数dateList
        List<LocalDate> dateList = new ArrayList<>();
        dateList.add(begin);
        while (!begin.equals(end)){
            begin= begin.plusDays(1);
            dateList.add(begin);
        }
        //第二个参数totalUserList
        List<Integer> totalUserList = new ArrayList<>();
        //第三个参数newUserList
        List<Integer> newUserList = new ArrayList<>();

        for (LocalDate date : dateList) {
            //获取日期中的最大值和最小值
            LocalDateTime beginTime = LocalDateTime.of(date, LocalTime.MIN);
            LocalDateTime endTime = LocalDateTime.of(date, LocalTime.MAX);
            Map map = new HashMap();

            map.put("endTime",endTime);
            //select count(id) from user where create_time < ?
            Integer count = userMapper.countByMap(map);

            map.put("beginTime",beginTime);
            //select count(id) from user  where create_time > ? and create_time < ?
            Integer newCount = userMapper.countByMap(map);
            totalUserList.add(count);
            newUserList.add(newCount);
        }
        return UserReportVO
                .builder()
                .dateList(StringUtils.join(dateList,","))
                .newUserList(StringUtils.join(newUserList,","))
                .totalUserList(StringUtils.join(totalUserList,","))
                .build();
    }
}
