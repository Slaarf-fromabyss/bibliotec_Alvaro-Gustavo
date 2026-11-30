
package br.edu.escola.BiblioTec.controller.web;

import br.edu.escola.BiblioTec.model.Leitor;
import br.edu.escola.BiblioTec.model.TipoLeitor;
import br.edu.escola.BiblioTec.service.LeitorService;

import jakarta.validation.Valid;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import br.edu.escola.BiblioTec.service.RegraNegocioException;

@Controller
@RequestMapping("/leitores")
public class LeitorController {

    private final LeitorService leitorService;

    public LeitorController(LeitorService leitorService) {
        this.leitorService = leitorService;
    }

    @ModelAttribute("tipos")
    public TipoLeitor[] tipos() {
        return TipoLeitor.values();
    }

    @GetMapping
    public String listar(Model model) {
        model.addAttribute("leitores", leitorService.listarTodos());
        return "leitores/lista";
    }

    @GetMapping("/novo")
    public String novo(Model model) {
        model.addAttribute("leitor", new Leitor());
        return "leitores/form";
    }

    @PostMapping
    public String salvar(
            @Valid @ModelAttribute("leitor") Leitor leitor,
            BindingResult resultado,
            Model model,
            RedirectAttributes redirectAttributes) {

        if (resultado.hasErrors()) {
            return "leitores/form";
        }

        try {
            leitorService.salvar(leitor);
        } catch (IllegalArgumentException e) {
            resultado.rejectValue("matricula", "matricula.duplicada", e.getMessage());
            return "leitores/form";
        }

        redirectAttributes.addFlashAttribute(
                "mensagem", "Leitor salvo com sucesso!"
        );

        return "redirect:/leitores";
    }

    @GetMapping("/{id}/editar")
    public String editar(@PathVariable Long id, Model model) {
        model.addAttribute("leitor", leitorService.buscarPorId(id));
        return "leitores/form";
    }

    @PostMapping("/{id}/excluir")
    public String excluir(
            @PathVariable Long id,
            RedirectAttributes redirectAttributes) {

        try {
            leitorService.excluir(id);

            redirectAttributes.addFlashAttribute(
                    "mensagem", "Leitor excluído com sucesso!"
            );

        } catch (RegraNegocioException e) {
            redirectAttributes.addFlashAttribute(
                    "erro", e.getMessage()
            );
        }

        return "redirect:/leitores";
    }
}
