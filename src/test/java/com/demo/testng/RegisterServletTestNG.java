package com.demo.testng;

import com.demo.repository.DataStore;
import com.demo.servlet.RegisterServlet;
import jakarta.servlet.RequestDispatcher;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.Test;

import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;

public class RegisterServletTestNG {

    private RegisterServlet servlet;
    private HttpServletRequest request;
    private HttpServletResponse response;
    private RequestDispatcher dispatcher;

    @BeforeMethod(alwaysRun = true)
    public void setUp() {
        DataStore.getInstance().reset();
        servlet = new RegisterServlet();
        request = mock(HttpServletRequest.class);
        response = mock(HttpServletResponse.class);
        dispatcher = mock(RequestDispatcher.class);

        when(request.getContextPath()).thenReturn("");
        when(request.getRequestDispatcher(anyString())).thenReturn(dispatcher);
    }

    @Test(groups = {"smoke", "regression"})
    public void doPost_ValidRegistration_RedirectsToLoginWithFlag() throws Exception {
        when(request.getParameter("username")).thenReturn("sv_test01");
        when(request.getParameter("email")).thenReturn("svtest01@fpt.edu.vn");
        when(request.getParameter("password")).thenReturn("Pass@123");
        when(request.getParameter("confirmPassword")).thenReturn("Pass@123");

        servlet.doPost(request, response);

        verify(response).sendRedirect("/login?registered=true");
    }

    @Test(groups = {"regression"})
    public void doPost_MismatchedPassword_SetsErrorAndForwardsToRegister() throws Exception {
        when(request.getParameter("username")).thenReturn("sv_test02");
        when(request.getParameter("email")).thenReturn("svtest02@fpt.edu.vn");
        when(request.getParameter("password")).thenReturn("Pass@123");
        when(request.getParameter("confirmPassword")).thenReturn("Other@123");

        servlet.doPost(request, response);

        verify(request).setAttribute("error", "Xac nhan mat khau khong khop");
        verify(request).setAttribute("username", "sv_test02");
        verify(request).setAttribute("email", "svtest02@fpt.edu.vn");
        verify(request).getRequestDispatcher("/WEB-INF/views/register.jsp");
        verify(dispatcher).forward(request, response);
    }
}
