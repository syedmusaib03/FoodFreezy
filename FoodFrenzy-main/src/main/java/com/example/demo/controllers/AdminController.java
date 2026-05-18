package com.example.demo.controllers;

import java.security.Principal;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

import com.example.demo.count.*;
import com.example.demo.entities.*;
import com.example.demo.loginCredentials.*;
import com.example.demo.services.*;
import jakarta.validation.Valid;

@Controller
public class AdminController {
	@Autowired
	private UserServices services;
	@Autowired
	private AdminServices adminServices;
	@Autowired
	private ProductServices productServices;	
	@Autowired
	private OrderServices orderServices;
	@Autowired
	private PasswordEncoder passwordEncoder;

	private String email;
	private User user;
	@PostMapping("/adminLogin")
	public String  getAllData(  @ModelAttribute("adminLogin") AdminLogin login, Model model)
	{
		String email=login.getEmail();
		String password=login.getPassword();
		if(adminServices.validateAdminCredentials(email, password))
		{
			return "redirect:/admin/services";
		}
		else {
			model.addAttribute("error", "Invalid email or password");
			return "Login";
		}

	}

	@PostMapping("/userLogin")
	public String userLogin( @ModelAttribute("userLogin") UserLogin login,Model model)
	{

		email=login.getUserEmail();
		String password=login.getUserPassword();
		User found = this.services.getUserByEmail(email);
		if(found != null && passwordEncoder.matches(password, found.getUpassword()))
		{
			user = found;
			List<Orders> ordersAll = this.orderServices.getOrdersForUser(user);
			List<Orders> cart = new ArrayList<>();
			List<Orders> placed = new ArrayList<>();
			if(ordersAll!=null) {
				for(Orders o: ordersAll) {
					if(o!=null && o.isInCart()) cart.add(o);
					else placed.add(o);
				}
			}
			List<Product> products = this.productServices.getAllProducts();
			model.addAttribute("orders", placed);
			model.addAttribute("cart", cart);
			model.addAttribute("products", products);
			model.addAttribute("name", user.getUname());
			return "BuyProduct";
		}
		else
		{
			model.addAttribute("error2", "Invalid email or password");
			return "Login";
		}

	}
	@PostMapping("/product/search")
	public String seachHandler(@RequestParam("productName") String name,Model model)
	{

		Product product=this.productServices.getProductByName(name);
		if(product==null)
		{
			model.addAttribute("message", "SORRY...!  Product Unavailable");
			model.addAttribute("product", product);
			List<Orders> orders = this.orderServices.getOrdersForUser(user);
			model.addAttribute("orders", orders);
			return "BuyProduct";
		}
		List<Orders> orders = this.orderServices.getOrdersForUser(user);
		model.addAttribute("orders", orders);
		model.addAttribute("product", product);
		return "BuyProduct";

	} 

	@PostMapping("/product/search2")
	public String searchHandler2(@RequestParam("productName") String name, Model model) {
		Product product = this.productServices.getProductByName(name);
		List<Product> products = this.productServices.getAllProducts();
		List<Orders> ordersAll = this.orderServices.getOrdersForUser(user);
		List<Orders> cart = new ArrayList<>();
		List<Orders> placed = new ArrayList<>();
		if (ordersAll != null) {
			for (Orders o : ordersAll) {
				if (o != null && o.isInCart())
					cart.add(o);
				else
					placed.add(o);
			}
		}
		if (product == null) {
			model.addAttribute("message", "SORRY...!  Product Unavailable");
			model.addAttribute("product", product);
			model.addAttribute("orders", placed);
			model.addAttribute("cart", cart);
			model.addAttribute("products", products);
			return "BuyProduct";
		}
		model.addAttribute("orders", placed);
		model.addAttribute("cart", cart);
		model.addAttribute("product", product);
		model.addAttribute("products", products);
		return "BuyProduct";
	}

	@PostMapping("/cart/add")
	public String addToCart(@RequestParam("oName") String name, @RequestParam("oPrice") double price,
							@RequestParam("oQuantity") int qty, Model model) {
		if (user == null) {
			model.addAttribute("error2", "Please login first");
			return "Login";
		}
		Orders order = new Orders();
		order.setoName(name);
		order.setoPrice(price);
		order.setoQuantity(qty);
		double total = Logic.countTotal(price, qty);
		order.setTotalAmmout(total);
		order.setUser(user);
		order.setOrderDate(null);
		order.setInCart(true);
		this.orderServices.saveOrder(order);
		List<Orders> ordersAll = this.orderServices.getOrdersForUser(user);
		List<Orders> cart = new ArrayList<>();
		List<Orders> placed = new ArrayList<>();
		if (ordersAll != null) {
			for (Orders o : ordersAll) {
				if (o != null && o.isInCart())
					cart.add(o);
				else
					placed.add(o);
			}
		}
		List<Product> products = this.productServices.getAllProducts();
		model.addAttribute("orders", placed);
		model.addAttribute("cart", cart);
		model.addAttribute("products", products);
		model.addAttribute("name", user.getUname());
		return "BuyProduct";
	}

	@GetMapping("/admin/services")
	public String returnBack(Model model)
	{
		List<User> users= this.services.getAllUser();
		List<Admin>admins=this.adminServices.getAll(); 
		List<Product>products=this.productServices.getAllProducts();
		List<Orders> orders = this.orderServices.getOrders();
		model.addAttribute("users",users);
		model.addAttribute("admins", admins);
		model.addAttribute("products", products);
		model.addAttribute("orders", orders);

		return "Admin_Page";
	}
	@GetMapping("/addAdmin")
	public String addAdminPage()
	{
		return "Add_Admin";
	}
	@PostMapping("addingAdmin")
	public String addAdmin( @ModelAttribute Admin admin)
	{

		this.adminServices.addAdmin(admin);
		return "redirect:/admin/services";

	}
	@GetMapping("/updateAdmin/{adminId}")
	public String update(@PathVariable("adminId") int id,Model model)
	{
		Admin admin = this.adminServices.getAdmin(id);
		model.addAttribute("admin", admin);
		return "Update_Admin";
	}
	@GetMapping("/updatingAdmin/{id}")
	public String updateAdmin(@ModelAttribute Admin admin,@PathVariable("id") int id)
	{
		this.adminServices.update(admin, id);
		return "redirect:/admin/services";
	}
	@GetMapping("/deleteAdmin/{id}")
	public String deleteAdmin(@PathVariable("id") int id)
	{
		this.adminServices.delete(id);
		return "redirect:/admin/services";
	}
	@GetMapping("/addProduct")
	public String addProduct()
	{
		return "Add_Product";
	}
	
	@GetMapping("/updateProduct/{productId}")
	public String updateProduct(@PathVariable("productId") int id,Model model)
	{
		Product product=this.productServices.getProduct(id);
		System.out.println(product);
		model.addAttribute("product", product);
		return "Update_Product";
	}

	@GetMapping("/addUser")
	public String addUser()
	{
		return "Add_User";
	}

	@GetMapping("/updateUser/{userId}")
	public String updateUserPage(@PathVariable("userId") int id,Model model)
	{
		User user = this.services.getUser(id);
		model.addAttribute("user", user);
		return "Update_User";
	}

	@PostMapping("/product/order")
	public String orderHandler(@ModelAttribute() Orders order,Model model)
	{
		double  totalAmount = Logic.countTotal(order.getoPrice(),order.getoQuantity());
		order.setTotalAmmout(totalAmount);
		order.setUser(user);
		Date d=new Date();
		order.setOrderDate(d);
		this.orderServices.saveOrder(order);
		model.addAttribute("amount",totalAmount);
		return "Order_success";
	}

	@GetMapping("/product/back")
	public String back(Model model)
	{
		List<Orders> ordersAll = this.orderServices.getOrdersForUser(user);
		List<Orders> cart = new ArrayList<>();
		List<Orders> placed = new ArrayList<>();
		if(ordersAll!=null){
			for(Orders o: ordersAll){
				if(o!=null && o.isInCart()) cart.add(o);
				else placed.add(o);
			}
		}
		List<Product> products = this.productServices.getAllProducts();
		model.addAttribute("orders", placed);
		model.addAttribute("cart", cart);
		model.addAttribute("products", products);
		return "BuyProduct";
	}

}