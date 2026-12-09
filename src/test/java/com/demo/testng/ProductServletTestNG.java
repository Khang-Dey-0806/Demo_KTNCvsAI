package com.demo.testng;

import com.demo.model.User;
import com.demo.repository.DataStore;
import com.demo.servlet.ProductServlet;
import jakarta.servlet.RequestDispatcher;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.Test;

import static org.mockito.ArgumentMatchers.anyList;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;

public class ProductServletTestNG {

    private ProductServlet servlet;
    private HttpServletRequest request;
    private HttpServletResponse response;
    private HttpSession session;
    private RequestDispatcher dispatcher;

    @BeforeMethod(alwaysRun = true)
    public void setUp() {
        DataStore.getInstance().reset();
        servlet = new ProductServlet();
        request = mock(HttpServletRequest.class);
        response = mock(HttpServletResponse.class);
        session = mock(HttpSession.class);
        dispatcher = mock(RequestDispatcher.class);

        when(request.getContextPath()).thenReturn("");
        when(request.getRequestDispatcher(anyString())).thenReturn(dispatcher);
    }

    private void mockAuthenticatedSession() {
        User admin = new User(1, "admin", "Admin@123", "admin@minishop.vn", "ADMIN", true);
        when(request.getSession(false)).thenReturn(session);
        when(session.getAttribute("currentUser")).thenReturn(admin);
    }

    @Test(groups = {"smoke", "regression"})
    public void doGet_Unauthenticated_RedirectsToLogin() throws Exception {
        when(request.getSession(false)).thenReturn(null);

        servlet.doGet(request, response);

        verify(response).sendRedirect("/login");
        verify(dispatcher, never()).forward(request, response);
    }

    @Test(groups = {"regression"})
    public void doGet_AuthenticatedWithKeyword_ForwardsProductsList() throws Exception {
        mockAuthenticatedSession();
        when(request.getParameter("keyword")).thenReturn("Keychron");

        servlet.doGet(request, response);

        verify(request).setAttribute(eq("products"), anyList());
        verify(request).setAttribute("keyword", "Keychron");
        verify(request).getRequestDispatcher("/WEB-INF/views/products.jsp");
        verify(dispatcher).forward(request, response);
    }

    @Test(groups = {"regression"})
    public void doGet_DeleteExistingProduct_SetsSuccessMessage() throws Exception {
        mockAuthenticatedSession();
        when(request.getParameter("action")).thenReturn("delete");
        when(request.getParameter("id")).thenReturn("1");

        servlet.doGet(request, response);

        verify(request).setAttribute("success", "Xoa san pham thanh cong!");
        verify(dispatcher).forward(request, response);
    }

    @Test(groups = {"regression"})
    public void doPost_CreateValidProduct_SetsSuccessAndForwards() throws Exception {
        mockAuthenticatedSession();
        when(request.getParameter("id")).thenReturn("");
        when(request.getParameter("code")).thenReturn("SP005");
        when(request.getParameter("name")).thenReturn("Loa Bluetooth JBL");
        when(request.getParameter("price")).thenReturn("1500000");
        when(request.getParameter("quantity")).thenReturn("12");
        when(request.getParameter("category")).thenReturn("Am thanh");

        servlet.doPost(request, response);

        verify(request).setAttribute("success", "Them san pham thanh cong!");
        verify(request).setAttribute(eq("products"), anyList());
        verify(dispatcher).forward(request, response);
    }

    @Test(groups = {"regression"})
    public void doPost_InvalidNumberFormat_SetsErrorAndForwards() throws Exception {
        mockAuthenticatedSession();
        when(request.getParameter("id")).thenReturn("");
        when(request.getParameter("code")).thenReturn("SP006");
        when(request.getParameter("name")).thenReturn("San pham loi gia");
        when(request.getParameter("price")).thenReturn("abc");
        when(request.getParameter("quantity")).thenReturn("5");
        when(request.getParameter("category")).thenReturn("Phu kien");

        servlet.doPost(request, response);

        verify(request).setAttribute("error", "Gia hoac so luong phai la so hop le");
        verify(dispatcher).forward(request, response);
    }
}
