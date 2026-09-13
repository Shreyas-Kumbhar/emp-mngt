package com.emp.app.controller;

import com.emp.app.model.Employee;
import com.emp.app.repository.EmployeeRepository;
import jakarta.validation.Valid;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;

@Controller
public class EmployeeController {

    private final EmployeeRepository repo;

    public EmployeeController(EmployeeRepository repo) {
        this.repo = repo;
    }

    // ── Home: list all employees ──────────────────────────────────────────────

    @GetMapping("/")
    public String home(Model model) {
        model.addAttribute("employees", repo.findAll());
        return "index";
    }

    // ── Add employee ──────────────────────────────────────────────────────────

    @GetMapping("/add")
    public String addForm(Model model) {
        model.addAttribute("employee", new Employee());
        return "add-employee";
    }

    @PostMapping("/save")
    public String saveEmployee(@Valid @ModelAttribute Employee employee,
                               BindingResult result,
                               Model model) {
        if (result.hasErrors()) {
            // id == null  →  we came from add-employee form
            // id != null  →  we came from employee (edit) form
            return employee.getId() == null ? "add-employee" : "employee";
        }
        repo.save(employee);
        return "redirect:/";
    }

    // ── Edit employee ─────────────────────────────────────────────────────────

    @GetMapping("/edit/{id}")
    public String editForm(@PathVariable Long id, Model model) {
        Employee employee = repo.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Invalid employee id: " + id));
        model.addAttribute("employee", employee);
        return "employee";
    }

    // ── Delete employee ───────────────────────────────────────────────────────

    @GetMapping("/delete/{id}")
    public String deleteEmployee(@PathVariable Long id) {
        repo.deleteById(id);
        return "redirect:/";
    }

    // ── Register employee ─────────────────────────────────────────────────────

    @GetMapping("/register")
    public String registerForm(Model model) {
        model.addAttribute("employee", new Employee());
        return "register";
    }

    @PostMapping("/register")
    public String registerEmployee(@Valid @ModelAttribute Employee employee,
                                   BindingResult result,
                                   Model model) {
        if (result.hasErrors()) {
            return "register";
        }
        Employee saved = repo.save(employee);
        model.addAttribute("employee", saved);
        return "success";
    }
}
