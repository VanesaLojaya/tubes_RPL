package demo.config;

import demo.repository.PetugasRepository;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import org.springframework.web.servlet.HandlerInterceptor;

/** Petugas yang belum login (atau akunnya sudah tidak ada) dikembalikan ke halaman login. */
public class PetugasInterceptor implements HandlerInterceptor {

    private final PetugasRepository repo;

    public PetugasInterceptor(PetugasRepository repo) {
        this.repo = repo;
    }

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler)
            throws Exception {
        HttpSession session = request.getSession(false);
        Object id = session == null ? null : session.getAttribute("petugasId");

        if (id == null || !repo.existsById(id.toString())) {
            response.sendRedirect(request.getContextPath() + "/login");   // ganti ke URL login petugas kalau sudah ada
            return false;
        }
        return true;
    }
}