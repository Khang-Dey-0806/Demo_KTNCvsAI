package com.demo.testng;

import com.demo.model.User;
import com.demo.repository.DataStore;
import com.demo.servlet.LoginServlet;
import jakarta.servlet.RequestDispatcher;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.Test;

import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;

public class LoginServletTestNG {

    private LoginServlet servlet;
    private HttpServletRequest request;
    private HttpServletResponse response;
    private HttpSession session;
    private RequestDispatcher dispatcher;

    @BeforeMethod(alwaysRun = true)
    public void setUp() {
        DataStore.getInstance().reset();
        servlet = new LoginServlet();
        request = mock(HttpServletRequest.class);
        response = mock(HttpServletResponse.class);
        session = mock(HttpSession.class);
        dispatcher = mock(RequestDispatcher.class);

        when(request.getContextPath()).thenReturn("");
        when(request.getRequestDispatcher(anyString())).thenReturn(dispatcher);
    }

    @Test(groups = {"smoke", "regression"})
    public void doGet_WithRegisteredTrue_SetsSuccessAndForwardsToLogin() throws Exception {
        when(request.getParameter("registered")).thenReturn("true");

        servlet.doGet(request, response);

        verify(request).setAttribute(eq("success"), anyString());
        verify(request).getRequestDispatcher("/WEB-INF/views/login.jsp");
        verify(dispatcher).forward(request, response);
    }

    @Test(groups = {"smoke", "regression"})
    public void doPost_ValidCredentials_SetsSessionAndRedirectsToProducts() throws Exception {
        when(request.getParameter("username")).thenReturn("admin");
        when(request.getParameter("password")).thenReturn("Admin@123");
        when(request.getSession(true)).thenReturn(session);

        servlet.doPost(request, response);

        verify(session).setAttribute(eq("currentUser"), any(User.class));
        verify(response).sendRedirect("/products");
    }

    @Test(groups = {"regression"})
    public void doPost_WrongPassword_SetsErrorAndForwardsToLogin() throws Exception {
        when(request.getParameter("username")).thenReturn("admin");
        when(request.getParameter("password")).thenReturn("WrongPass");

        servlet.doPost(request, response);

        verify(request).setAttribute(eq("error"), anyString());
        verify(request).setAttribute("username", "admin");
        verify(request).getRequestDispatcher("/WEB-INF/views/login.jsp");
        verify(dispatcher).forward(request, response);
    }

    @Test(groups = {"regression"})
    public void doPost_LockedUser_SetsErrorAndForwardsToLogin() throws Exception {
        when(request.getParameter("username")).thenReturn("lockeduser");
        when(request.getParameter("password")).thenReturn("Lock@123");

        servlet.doPost(request, response);

        verify(request).setAttribute("error", "Tai khoan da bi khoa");
        verify(dispatcher).forward(request, response);
    }
}
