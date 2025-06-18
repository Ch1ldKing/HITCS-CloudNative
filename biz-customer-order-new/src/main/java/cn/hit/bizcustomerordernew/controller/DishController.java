package cn.hit.bizcustomerordernew.controller;

import cn.hit.bizcustomerordernew.entity.Dish;
import cn.hit.bizcustomerordernew.service.DishService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/user")
public class DishController {

    @Autowired
    private DishService dishService;

    // 获取所有菜品
    @GetMapping("/dishes")
    public List<Dish> getAllDishes() {
        return dishService.getAllDishes();
    }

    // 根据ID获取菜品
    @GetMapping("/dishes/{id}")
    public Dish getDishById(@PathVariable Long id) {
        return dishService.getDishById(id);
    }

    // 根据菜名获取菜品
    @GetMapping("/dishes/title/{title}")
    public Dish getDishByTitle(@PathVariable String title) {
        return dishService.getDishByTitle(title);
    }


}
