
package br.edu.escola.BiblioTec.controller.web;

import br.edu.escola.BiblioTec.repository.LivroRepository;
import br.edu.escola.BiblioTec.repository.LeitorRepository;
import br.edu.escola.BiblioTec.service.EmprestimoService;
import br.edu.escola.BiblioTec.service.RegraNegocioException;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/emprestimos")
public class EmprestimoController {

    private final EmprestimoService emprestimoService;
    private final LivroRepository livroRepository;
    private final LeitorRepository leitorRepository;

    public EmprestimoController(
            EmprestimoService emprestimoService,
            LivroRepository livroRepository,
            LeitorRepository leitorRepository) {
        this.emprestimoService = emprestimoService;
        this.livroRepository = livroRepository;
        this.leitorRepository = leitorRepository;
    }

    @GetMapping
    public String listar(Model model) {
        model.addAttribute("emprestimos", emprestimoService.listarTodos());
        model.addAttribute("titulo", "Empréstimos");
        return "emprestimos/lista";
    }

    @GetMapping("/atrasados")
    public String listarAtrasados(Model model) {
        model.addAttribute("emprestimos", emprestimoService.listarAtrasados());
        model.addAttribute("titulo", "Empréstimos atrasados");
        return "emprestimos/lista";
    }

    @GetMapping("/ativos")
    public String listarAtivos(Model model) {
        model.addAttribute("emprestimos", emprestimoService.listarAtivos());
        model.addAttribute("titulo", "Empréstimos ativos");
        return "emprestimos/lista";
    }

    @GetMapping("/devolvidos")
    public String listarDevolvidos(Model model) {
        model.addAttribute("emprestimos", emprestimoService.listarDevolvidos());
        model.addAttribute("titulo", "Empréstimos devolvidos");
        return "emprestimos/lista";
    }

    @GetMapping("/novo")
    public String novo(Model model) {
        model.addAttribute("livros", livroRepository.findAll());
        model.addAttribute("leitores", leitorRepository.findAll());
        return "emprestimos/form";
    }

    @PostMapping
    public String salvar(
            @RequestParam Long livroId,
            @RequestParam Long leitorId,
            RedirectAttributes redirectAttributes) {

        try {
            emprestimoService.registrar(livroId, leitorId);
            redirectAttributes.addFlashAttribute(
                    "sucesso", "Empréstimo registrado com sucesso!");
        } catch (RegraNegocioException e) {
            redirectAttributes.addFlashAttribute("erro", e.getMessage());
            return "redirect:/emprestimos/novo";
        }

        return "redirect:/emprestimos";
    }

    @PostMapping("/{id}/devolver")
    public String devolver(
            @PathVariable Long id,
            RedirectAttributes redirectAttributes) {

        try {
            emprestimoService.devolver(id);
            redirectAttributes.addFlashAttribute(
                    "sucesso", "Livro devolvido com sucesso!");
        } catch (RegraNegocioException e) {
            redirectAttributes.addFlashAttribute("erro", e.getMessage());
        }

        return "redirect:/emprestimos";
    }
}
