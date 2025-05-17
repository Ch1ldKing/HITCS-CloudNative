package cn.hit.bizcustomerordernew.mapper;

import cn.hit.bizcustomerordernew.entity.Dish;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.util.List;


@Mapper
public interface DishMapper {

    @Select("SELECT id, title, daily_price, inventory FROM dishes")
    List<Dish> findAll();

    @Select("SELECT id, title, daily_price, inventory FROM dishes WHERE id = #{id}")
    Dish findById(@Param("id") Long id);
}
