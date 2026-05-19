package com.example.medicalstore.user;

import jakarta.servlet.http.HttpSession;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Controller
public class UserController {

    @Autowired
    private UserService userService;

    @GetMapping("/login")
    public String loginPage() { return "login"; }

    @PostMapping("/login")
    public String doLogin(@RequestParam String email,
                          @RequestParam String password,
                          HttpSession session,
                          Model model) {
        User user = userService.login(email, password);
        if (user != null) {
            if (user.getRole().equals("ADMIN")) {
                return "redirect:/admin";
            }
            session.setAttribute("loggedInUser", user);
            return "redirect:/dashboard";
        }
        model.addAttribute("error", "Invalid email or password");
        return "login";
    }

    @GetMapping("/logout")
    public String logout(HttpSession session) {
        session.removeAttribute("loggedInUser");
        return "redirect:/login";
    }

    @GetMapping("/dashboard")
    public String dashboard(HttpSession session, Model model) {
        User user = (User) session.getAttribute("loggedInUser");
        if (user == null) return "redirect:/login";
        model.addAttribute("user", user);
        return "user-dashboard";
    }

    @GetMapping("/register")
    public String registerPage() { return "register"; }

    @PostMapping("/register")
    public String doRegister(@RequestParam String name,
                             @RequestParam String email,
                             @RequestParam String password,
                             @RequestParam(defaultValue = "0") int age,
                             @RequestParam(defaultValue = "") String address,
                             @RequestParam(defaultValue = "None") String disabilities,
                             @RequestParam(defaultValue = "None") String chronicIllnesses,
                             Model model) {
        try {
            Customer c = new Customer(
                    userService.generateId(), name, email, password,
                    age, address, disabilities, chronicIllnesses);
            userService.register(c);
            return "redirect:/login";
        } catch (IllegalArgumentException e) {
            model.addAttribute("error", e.getMessage());
            return "register";
        }
    }

    @GetMapping("/users")
    public String listUsers(Model model) {
        List<User> users = userService.getAllUsers();
        model.addAttribute("users", users);
        model.addAttribute("userCount", users.size());
        return "user-list";
    }

    @GetMapping("/users/profile")
    public String viewProfile(@RequestParam String id, Model model) {
        User user = userService.findById(id);
        if (user == null) return "redirect:/users";
        model.addAttribute("user", user);
        return "user-profile";
    }

    @GetMapping("/users/edit")
    public String editForm(@RequestParam String id, Model model) {
        model.addAttribute("user", userService.findById(id));
        return "user-edit";
    }

    @PostMapping("/users/edit")
    public String doEdit(@RequestParam String userId,
                         @RequestParam String name,
                         @RequestParam String email,
                         @RequestParam int age,
                         @RequestParam String address,
                         @RequestParam(defaultValue = "None") String disabilities,
                         @RequestParam(defaultValue = "None") String chronicIllnesses,
                         HttpSession session) {
        userService.update(userId, name, email, age, address, disabilities, chronicIllnesses);
        User updatedUser = userService.findById(userId);
        if (session.getAttribute("loggedInUser") != null) {
            session.setAttribute("loggedInUser", updatedUser);
        }
        User loggedIn = (User) session.getAttribute("loggedInUser");
        if (loggedIn != null && loggedIn.getUserId().equals(userId)) {
            return "redirect:/dashboard";
        }
        return "redirect:/users";
    }

    @GetMapping("/users/delete")
    public String doDelete(@RequestParam String id) {
        userService.delete(id);
        return "redirect:/users";
    }
}