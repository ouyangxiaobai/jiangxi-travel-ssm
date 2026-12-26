package com.ischoolbar.programmer.controller.admin;

import java.util.Date;
import java.util.HashMap;
import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.util.StringUtils;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseBody;

import com.ischoolbar.programmer.entity.admin.HotelPictures;
import com.ischoolbar.programmer.page.admin.Page;
import com.ischoolbar.programmer.service.admin.HotelPicturesService;

/**
 * 酒店图片管理控制器
 * @author llq
 *
 */
@RequestMapping("/admin/hotel_gall")
@Controller
public class HotelGallController {
	
	@Autowired
	private HotelPicturesService hotelPicutresService;
	
	
	
	/**
	 * 获取酒店图片列表
	 * @param page
	 * @param content
	 * @param roleId
	 * @param sex
	 * @return
	 */
	@RequestMapping(value="/list",method=RequestMethod.POST)
	@ResponseBody
	public Map<String, Object> getList(Page page,
			@RequestParam(name="title",required=false,defaultValue="")
	String title
	,@RequestParam(name="hid",required=false)Long hid
			){
		page.setRows(9999);
		Map<String, Object> ret = new HashMap<String, Object>();
		Map<String, Object> queryMap = new HashMap<String, Object>();
		queryMap.put("title", title);
		queryMap.put("hid", hid);
		queryMap.put("offset", page.getOffset());
		queryMap.put("pageSize", page.getRows());
		ret.put("rows", hotelPicutresService.findList(queryMap));
		ret.put("total", hotelPicutresService.getTotal(queryMap));
		return ret;
	}
	
	/**
	 * 添加酒店图片操作
	 * @param user
	 * @return
	 */
	@RequestMapping(value="/add",method=RequestMethod.POST)
	@ResponseBody
	public Map<String, String> add(HotelPictures hotelPictures){
		Map<String, String> ret = new HashMap<String, String>();
		ret.put("type", "error");
		if(hotelPictures == null){
			ret.put("msg", "请填写正确的酒店图片信息！");
			return ret;
		}
		if(StringUtils.isEmpty(hotelPictures.getTitle())){
			ret.put("msg", "请填写酒店图片标题！");
			return ret;
		}
		if(StringUtils.isEmpty(hotelPictures.getPhoto())){
			ret.put("msg", "请上传图片！");
			return ret;
		}
		if(StringUtils.isEmpty(hotelPictures.getHid())){
			ret.put("msg", "未找到该酒店！");
			return ret;
		}
		hotelPictures.setCreateTime(new Date());
		if(hotelPicutresService.add(hotelPictures) <= 0){
			ret.put("msg", "酒店图片添加失败，请联系管理员！");
			return ret;
		}
		ret.put("type", "success");
		ret.put("msg", "酒店图片添加成功！");
		return ret;
	}
	
	
	/**
	 * 酒店图片编辑操作
	 * @param hotelPictures
	 * @return
	 */
	@ResponseBody
	@PostMapping("/edit")
	public Map<String,Object> edit(HotelPictures hotelPictures){
		Map<String, Object> ret = new HashMap<>();
		ret.put("type", "error");
		if(hotelPictures==null) {
			ret.put("msg", "请填写酒店图片信息");
			return ret;
		}
		if(hotelPictures.getId()==null) {
			ret.put("msg", "请选择要编辑的酒店图片信息");
			return ret;
		}
		if(StringUtils.isEmpty(hotelPictures.getPhoto())){
			ret.put("msg", "请上传图片！");
			return ret;
		}
		if(StringUtils.isEmpty(hotelPictures.getTitle())){
			ret.put("msg", "请填写酒店图片标题！");
			return ret;
		}
	
		if(StringUtils.isEmpty(hotelPictures.getHid())){
			ret.put("msg", "未找到该酒店！");
			return ret;
		}
		if(hotelPicutresService.edit(hotelPictures)<=0) {
			ret.put("msg", "酒店图片编辑失败");
			return ret;
		}
		ret.put("type", "success");
		ret.put("msg", "酒店图片编辑成功");
		return ret;
	}
	
	
	
	/**
	 * 批量删除酒店图片
	 * @param ids
	 * @return
	 */
	@RequestMapping(value="/delete",method=RequestMethod.POST)
	@ResponseBody
	public Map<String, String> delete(String ids){
		Map<String, String> ret = new HashMap<String, String>();
		if(StringUtils.isEmpty(ids)){
			ret.put("type", "error");
			ret.put("msg", "选择要删除的数据！");
			return ret;
		}
		if(ids.contains(",")){
			ids = ids.substring(0,ids.length()-1);
		}
		if(hotelPicutresService.delete(ids) <= 0){
			ret.put("type", "error");
			ret.put("msg", "酒店图片删除失败，请联系管理员！");
			return ret;
		}
		ret.put("type", "success");
		ret.put("msg", "酒店图片删除成功！");
		return ret;
	}
	
	
}
