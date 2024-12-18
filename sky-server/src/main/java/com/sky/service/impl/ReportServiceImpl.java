package com.sky.service.impl;

import com.sky.dto.GoodsSalesDTO;
import com.sky.entity.Orders;
import com.sky.mapper.OrderMapper;
import com.sky.mapper.UserMapper;
import com.sky.service.ReportService;
import com.sky.service.WorkSpaceService;
import com.sky.vo.*;
import org.apache.commons.lang3.StringUtils;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.xssf.usermodel.XSSFRow;
import org.apache.poi.xssf.usermodel.XSSFSheet;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import javax.servlet.ServletOutputStream;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.io.InputStream;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
public class ReportServiceImpl implements ReportService {
    @Autowired
    private OrderMapper orderMapper;
    @Autowired
    private WorkSpaceService workSpaceService;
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

    /**
     * 订单统计
     * @param begin
     * @param end
     * @return
     */
//    //日期，以逗号分隔，例如：2022-10-01,2022-10-02,2022-10-03
//    private String dateList;
//    //每日订单数，以逗号分隔，例如：260,210,215
//    private String orderCountList;
//    //每日有效订单数，以逗号分隔，例如：20,21,10
//    private String validOrderCountList;
//    //订单总数
//    private Integer totalOrderCount;
//    //有效订单数
//    private Integer validOrderCount;
//    //订单完成率
//    private Double orderCompletionRate;
    @Override
    public OrderReportVO getOrderStatistics(LocalDate begin, LocalDate end) {
        List<LocalDate> dateList = new ArrayList<>();
        dateList.add(begin);
        while (!begin.equals(end)){
            begin= begin.plusDays(1);
            dateList.add(begin);
        }
        //每日订单数
        List<Integer> orderCountList = new ArrayList<>();
        List<Integer> validOrderCountList = new ArrayList<>();
        //定义变量
        Integer countListOrder=0;
        Integer vCountListOrder=0;

        for (LocalDate date : dateList) {
            LocalDateTime beginTime = LocalDateTime.of(date, LocalTime.MIN);
            LocalDateTime endTime = LocalDateTime.of(date, LocalTime.MAX);
            Map map = new HashMap();
            map.put("begin",beginTime);
            map.put("end",endTime);
            //查询每天的订单总数 select count(id) from orders where order_time > ? and ordertime < ?
            Integer count = orderMapper.countByMap(map);
            //查询每天的有效订单数 select count(id) from orders where order_time > ? and ordertime < ? and status = 已完成
            map.put("status",Orders.COMPLETED);
            Integer validCount = orderMapper.countByMap(map);
            orderCountList.add(count);
            validOrderCountList.add(validCount);
            //计算时间区间内的区间订单总数量
            countListOrder = countListOrder + count;
            vCountListOrder = vCountListOrder + validCount;
        }
        Double orderCompletionRate =0.0;
        if (countListOrder != 0 && vCountListOrder != 0){
            orderCompletionRate = vCountListOrder.doubleValue() / countListOrder;
        }

        //计算区间内的有效订单数量
        return OrderReportVO
                .builder()
                .validOrderCountList(StringUtils.join(validOrderCountList,","))
                .orderCountList(StringUtils.join(orderCountList,","))
                .dateList(StringUtils.join(dateList,","))
                .validOrderCount(vCountListOrder)
                .totalOrderCount(countListOrder)
                .orderCompletionRate(orderCompletionRate)
                .build();
    }
    /**
     * 销量排行
     * @param begin
     * @param end
     * @return
     */
    @Override
    public SalesTop10ReportVO getSalesTop10Report(LocalDate begin, LocalDate end) {
        //数据库为localDatetime类型，需转换
        LocalDateTime beginTime = LocalDateTime.of(begin, LocalTime.MIN);
        LocalDateTime endTime = LocalDateTime.of(end, LocalTime.MAX);

        List<GoodsSalesDTO> goodsSalesDTOList = orderMapper.getTop10(beginTime,endTime);
        //遍历集合获取名字集合
        List<String> nameCollect = goodsSalesDTOList.stream().map(GoodsSalesDTO::getName).collect(Collectors.toList());
        //拼接元素
        String nameList = StringUtils.join(nameCollect, ",");

        //相同操作
        List<Integer> numberCollect = goodsSalesDTOList.stream().map(GoodsSalesDTO::getNumber).collect(Collectors.toList());
        String numberList = StringUtils.join(numberCollect, ",");

        return SalesTop10ReportVO.builder()
                .nameList(nameList)
                .numberList(numberList)
                .build();
    }

    /**
     * 导出运营数据报表
     * @param response
     */
    @Override
    public void exportBusinessData(HttpServletResponse response) {
        //1.查询数据库获取营业数据--近30天的
        LocalDate dateBegin = LocalDate.now().minusDays(30);//30天前
        LocalDate dateEnd = LocalDate.now().minusDays(1);

        //查询概览数据
        BusinessDataVO businessData = workSpaceService.getBusinessData(LocalDateTime.of(dateBegin, LocalTime.MIN), LocalDateTime.of(dateEnd, LocalTime.MAX));

        //2.通过POI将数据写入excel文件
        InputStream in = this.getClass().getClassLoader().getResourceAsStream("template/运营数据报表模板.xlsx");

        try {
            //通过模板文件创建一个新的excel文件
            XSSFWorkbook excel = new XSSFWorkbook(in);
            //获取sheet标签页
            XSSFSheet sheet = excel.getSheet("Sheet1");
            //填充数据
           sheet.getRow(1).getCell(1).setCellValue("时间："+ dateBegin+"至"+dateEnd);
            XSSFRow row = sheet.getRow(3);
            //获得第4行
            row.getCell(2).setCellValue(businessData.getTurnover());
            row.getCell(4).setCellValue(businessData.getOrderCompletionRate());
            row.getCell(6).setCellValue(businessData.getNewUsers());
            //获得第5行
            row = sheet.getRow(4);
            row.getCell(2).setCellValue(businessData.getValidOrderCount());
            row.getCell(4).setCellValue(businessData.getUnitPrice());
            //填充明细数据
            for (int i = 0; i <30 ;i++){
                LocalDate date = dateBegin.plusDays(i);
                //查询某一天的数据
                BusinessDataVO businessData1 = workSpaceService.getBusinessData(LocalDateTime.of(date, LocalTime.MIN), LocalDateTime.of(date, LocalTime.MAX));
                //获得某一行
                row = sheet.getRow(7 + i);
                row.getCell(1).setCellValue(date.toString());
                row.getCell(2).setCellValue(businessData.getTurnover());
                row.getCell(3).setCellValue(businessData.getValidOrderCount());
                row.getCell(4).setCellValue(businessData.getOrderCompletionRate());
                row.getCell(5).setCellValue(businessData.getUnitPrice());
                row.getCell(6).setCellValue(businessData.getNewUsers());

            }


            //3.通过输出流将excel文件下载到客户端
            ServletOutputStream out = response.getOutputStream();
            excel.write(out);
            //关闭资源
            out.close();
            excel.close();
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }
}
