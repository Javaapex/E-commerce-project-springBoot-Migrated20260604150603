package com.jtspringproject.JtSpringProject.controller;

.jtspringproject.JtSpringProject.controller;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.ui.Model;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class AdminControllerTest {

    @Mock
    private userService userService;

    @Mock
    private categoryService categoryService;

    @Mock
    private productService productService;

    @InjectMocks
    private AdminController adminController;

    @BeforeEach
    public void setup() {
        SecurityContextHolder.getContext().setAuthentication(new UsernamePasswordAuthenticationToken("username", "password"));
    }

    @Test
    public void testIndex() {
        Model model = new Model();
        String result = adminController.index(model);
        assertEquals("index", result);
    }

    @Test
    public void testIndexModelAttributes() {
        Model model = new Model();
        adminController.index(model);
        assertEquals("username", model.asMap().get("username"));
    }

    @Test
    public void testAdminLogin() {
        ModelAndView modelAndView = adminController.adminLogin("true");
        assertEquals("adminlogin", modelAndView.getViewName());
        assertEquals("Invalid username or password. Please try again.", modelAndView.getModel().get("msg"));
    }

    @Test
    public void testAdminHome() {
        ModelAndView modelAndView = adminController.adminHome();
        assertEquals("adminHome", modelAndView.getViewName());
        assertEquals("admin", modelAndView.getModel().get("admin"));
    }

    @Test
    public void testGetCategories() {
        when(categoryService.getCategories()).thenReturn(List.of(new Category()));
        ModelAndView modelAndView = adminController.getCategories();
        assertEquals(VIEW_CATEGORIES, modelAndView.getViewName());
        assertEquals(List.of(new Category()), modelAndView.getModel().get(VIEW_CATEGORIES));
    }

    @Test
    public void testAddCategory() {
        when(categoryService.addCategory(any())).thenReturn(true);
        String result = adminController.addCategory("categoryname");
        assertEquals("redirect:categories", result);
        verify(categoryService, times(1)).addCategory(any());
    }

    @Test
    public void testDeleteCategory() {
        when(categoryService.deleteCategory(any())).thenReturn(true);
        String result = adminController.deleteCategory(1);
        assertEquals(REDIRECT_ADMIN_CATEGORIES, result);
        verify(categoryService, times(1)).deleteCategory(any());
    }

    @Test
    public void testUpdateCategory() {
        when(categoryService.updateCategory(any(), any())).thenReturn(true);
        String result = adminController.updateCategory(1, "categoryname");
        assertEquals(REDIRECT_ADMIN_CATEGORIES, result);
        verify(categoryService, times(1)).updateCategory(any(), any());
    }

    @Test
    public void testGetProducts() {
        when(productService.getProducts()).thenReturn(List.of(new Product()));
        ModelAndView modelAndView = adminController.getProducts();
        assertEquals("products", modelAndView.getViewName());
        assertEquals(List.of(new Product()), modelAndView.getModel().get("products"));
    }

    @Test
    public void testGetProductsEmptyList() {
        when(productService.getProducts()).thenReturn(List.of());
        ModelAndView modelAndView = adminController.getProducts();
        assertEquals("products", modelAndView.getViewName());
        assertEquals("No products are available", modelAndView.getModel().get("msg"));
    }

    @Test
    public void testAddProduct() {
        when(categoryService.getCategories()).thenReturn(List.of(new Category()));
        when(productService.addProduct(any())).thenReturn(true);
        String result = adminController.addProduct("name", 1, 10, 10, 10, "description", "image");
        assertEquals(REDIRECT_ADMIN_PRODUCTS, result);
        verify(productService, times(1)).addProduct(any());
    }

    @Test
    public void testUpdateProduct() {
        when(productService.updateProduct(any(), any())).thenReturn(true);
        String result = adminController.updateProduct(1, "name", 1, 10, 10, 10, "description", "image");
        assertEquals(REDIRECT_ADMIN_PRODUCTS, result);
        verify(productService, times(1)).updateProduct(any(), any());
    }

    @Test
    public void testRemoveProduct() {
        when(productService.deleteProduct(any())).thenReturn(true);
        String result = adminController.removeProduct(1);
        assertEquals(REDIRECT_ADMIN_PRODUCTS, result);
        verify(productService, times(1)).deleteProduct(any());
    }

    @Test
    public void testGetCustomerDetail() {
        when(userService.getUsers()).thenReturn(List.of(new User()));
        ModelAndView modelAndView = adminController.getCustomerDetail();
        assertEquals("displayCustomers", modelAndView.getViewName());
        assertEquals(List.of(new User()), modelAndView.getModel().get("customers"));
    }

    @Test
    public void testProfileDisplay() {
        User user = new User();
        when(userService.getUserByUsername(any())).thenReturn(user);
        String result = adminController.profileDisplay(new Model());
        assertEquals("updateProfile", result);
        assertEquals(user.getId(), ((Model) result).asMap().get("userid"));
        assertEquals(user.getUsername(), ((Model) result).asMap().get("username"));
        assertEquals(user.getEmail(), ((Model) result).asMap().get("email"));
        assertEquals(user.getAddress(), ((Model) result).asMap().get("address"));
    }

    @Test
    public void testUpdateUserProfile() {
        User user = new User();
        when(userService.updateUserProfile(any(), any(), any(), any(), any())).thenReturn(user);
        String result = adminController.updateUserProfile(1, "username", "email", "password", "address");
        assertEquals("redirect:index", result);
        verify(userService, times(1)).updateUserProfile(any(), any(), any(), any(), any());
    }

    @Test
    public void testRefreshAuthenticatedPrincipal() {
        adminController.refreshAuthenticatedPrincipal("username");
        verify(SecurityContextHolder, times(1)).getContext().setAuthentication(any());
    }
}