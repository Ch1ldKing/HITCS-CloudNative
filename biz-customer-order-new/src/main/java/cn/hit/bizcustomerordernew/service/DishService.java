package cn.hit.bizcustomerordernew.service;

import cn.hit.bizcustomerordernew.entity.Dish;
import cn.hit.bizcustomerordernew.mapper.DishMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class DishService {

    @Autowired
    private DishMapper dishMapper;

    public List<Dish> getAllDishes() {
        return dishMapper.findAll();
    }


    public Dish getDishById(Long id) {
        return dishMapper.findById(id);
    }

    public Dish getDishByTitle(String title) {
        return dishMapper.findByTitle(title);
    }
}
