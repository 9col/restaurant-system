package com.sky.controller.user;

import com.sky.constant.StatusConstant;
import com.sky.entity.Dish;
import com.sky.result.Result;
import com.sky.service.DishService;
import com.sky.vo.DishVO;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.security.Key;
import java.util.List;

@RestController("userDishController")
@Api(tags = "C端浏览菜品接口")
@RequestMapping("/user/dish")
public class DishController {

    @Autowired
    private DishService dishService;

    @Autowired
    private RedisTemplate redisTemplate;
    /**
     * 根据分类id查询菜品
     * @param categoryId
     * @return
     */
    @GetMapping("/list")
    @ApiOperation("根据分类id查询菜品")
    public Result<List<DishVO>> list(Long categoryId){
        //构造key
        String key = "dish_"+categoryId;

        //查询redis中是否有菜品缓存
        List<DishVO> list = (List<DishVO>) redisTemplate.opsForValue().get(key);
        //如果有缓存则返回
        if (list != null){
            return Result.success(list);
        }
        //没有缓存则查询数据库
        //要查询启售中的菜品
        Dish dish = new Dish();
        dish.setStatus(StatusConstant.ENABLE);
        dish.setCategoryId(categoryId);
        list = dishService.getByCategoryIdWithFlavor(dish);
        //查询完后存入缓存
        redisTemplate.opsForValue().set(key,list);
        return Result.success(list);
    }
}
