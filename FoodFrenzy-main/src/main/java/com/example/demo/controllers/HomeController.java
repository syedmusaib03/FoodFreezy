package com.example.demo.controllers;
import java.util.List;

import com.example.demo.services.UserServices;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

import com.example.demo.entities.Product;
import com.example.demo.entities.User;  // CORRECT IMPORT
import com.example.demo.loginCredentials.AdminLogin;
import com.example.demo.services.ProductServices;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;

@Controller
public class HomeController
{
	@Autowired
	private ProductServices productServices;
	@Autowired
	private UserServices services;
	@Autowired
	private PasswordEncoder passwordEncoder;

	@GetMapping(value = {"/home", "/"})
	public String home()
	{
		return "Home";
	}

	@GetMapping("/products")
	public String products( Model model)
	{
		List<Product> allProducts = this.productServices.getAllProducts();
		model.addAttribute("products", allProducts);
		return "Products";
	}

	@GetMapping("/location")
	public String location()
	{
		return "Locate_us";
	}

	@GetMapping("/about")
	public String about()
	{
		return "About";
	}

	@GetMapping("/login")
	public String login(Model model)
	{
		model.addAttribute("adminLogin",new AdminLogin());
		return "Login";
	}

	@GetMapping("/register")
	public String registerPage(Model model) {
		model.addAttribute("userRegistration", new User());
		return "register";
	}

	@PostMapping("/register")
	public String registerUser(@ModelAttribute("userRegistration") User user, Model model) {
		try {
			// encode password before saving
			user.setUpassword(passwordEncoder.encode(user.getUpassword()));
			this.services.addUser(user);
			return "redirect:/login";
		} catch (Exception e) {
			model.addAttribute("error", "Registration failed. Please try again.");
			model.addAttribute("userRegistration", user);
			return "register";
		}
	}
}