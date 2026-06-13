package com.jbsystem.web.controller;

import java.util.ArrayList;
import java.util.List;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.ui.ModelMap;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import com.jbsystem.core.model.categoria.Categoria;
import com.jbsystem.core.model.enumeration.TipoCategoria;
import com.jbsystem.core.service.core.CategoriaService;
import com.jbsystem.web.exception.custom.ResourseExistException;

import jakarta.validation.Valid;

@Controller
@RequestMapping("/categorias")
public class CategoriaController {

    private CategoriaService service;

    public CategoriaController(CategoriaService service) {
        this.service = service;
    }

    @GetMapping("/list")
    public String getAll(Model model) {

        List<Categoria> categorias = service.getAll();
        model.addAttribute("categorias", categorias);
        model.addAttribute("categoria", new Categoria()); // objeto vazio para o form
        model.addAttribute("openModal", false); // garante que o modal não abre sozinho

        return "categoria/list";
    }

    @PostMapping("/save")
    public String save(@Valid Categoria categoria, 
        BindingResult result,Model model, RedirectAttributes attr) {

        if(result.hasErrors()) {
            // Mantém o objeto com erros e volta para a mesma página
            model.addAttribute("categoria", categoria);
            model.addAttribute("categorias", service.getAll()); // lista para tabela
            model.addAttribute("openModal", true); // força abrir modal novamente

            // return "redirect:/categorias/list";
            return "categoria/list";
        }

        try {
            var categoriaExist = service.findByNome(categoria.getNome());
            if(categoriaExist != null) {
                throw new ResourseExistException("Já existe uma categoria com o nome: "+categoria.getNome());
                // attr.addFlashAttribute("error", "Categoria ja cadastrada");
            }
            service.save(categoria);
            attr.addFlashAttribute("message", "Categoria salva com sucesso!");
        } catch (ResourseExistException e) {
            result.rejectValue("nome", e.getMessage(), e.getMessage());
            return "redirect:/categorias/list";
        }catch (Exception e) {
	    	attr.addAttribute("message", e.getMessage());
	    }    

        return "redirect:/categorias";
    }

    @PostMapping("/update")
    public String update(@Valid Categoria categoria, 
        BindingResult result,Model model, RedirectAttributes attr) {

        System.out.println("******categoria: ********"+categoria);    
        
        if(result.hasErrors()) {
            // Mantém o objeto com erros e volta para a mesma página
            model.addAttribute("categoria", categoria);
            model.addAttribute("categorias", service.getAll()); // lista para tabela
            model.addAttribute("openModal", true); // força abrir modal novamente

            // return "redirect:/categorias/list";
            return "categoria/list";
        }

        try {
            categoria.setId(categoria.getId());
            service.update(categoria);
            attr.addFlashAttribute("message", "Categoria atualizada com sucesso!");
            // var categoriaExist = service.findByNome(categoria.getNome());
            // if(categoriaExist != null) {
            //     throw new ResourseExistException("Já existe uma categoria com o nome: "+categoria.getNome());
            //     // attr.addFlashAttribute("error", "Categoria ja cadastrada");
            // }
        } catch (ResourseExistException e) {
            result.rejectValue("nome", e.getMessage(), e.getMessage());
            return "redirect:/categorias/list";
        }catch (Exception e) {
	    	attr.addAttribute("message", e.getMessage());
	    }    

        return "redirect:/categorias";
    }

    @GetMapping("/excluir/{id}")
    public String delete(@PathVariable Long id) {
        service.deletById(id);
        return "redirect:/categorias";
    }

    @GetMapping()
    public String listCategorias(
        @RequestParam(defaultValue = "0") int page,
        @RequestParam(defaultValue = "6") int size,
        Model model) {
        
        Pageable pageable = PageRequest.of(page, size, Sort.by("nome"));
        Page<Categoria> categoriaPage = service.getAll(pageable);

        int totalPages = categoriaPage.getTotalPages();
        int currentPage = categoriaPage.getNumber();

        List<Integer> pageNumbers = new ArrayList<>();
        if (totalPages > 0) {
            int window = 2; // páginas antes/depois da atual
            int start = Math.max(0, currentPage - window);
            int end = Math.min(totalPages - 1, currentPage + window);
            for (int i = start; i <= end; i++) {
                pageNumbers.add(i);
            }
        }

        model.addAttribute("categorias", categoriaPage.getContent());
        model.addAttribute("categoriaPage", categoriaPage);
        model.addAttribute("pageNumbers", pageNumbers);
        model.addAttribute("totalPages", totalPages);
        model.addAttribute("currentPage", currentPage);
        model.addAttribute("size", size); // <- ESSENCIAL

        model.addAttribute("openModal", false); // só true se houver erro de validação
        model.addAttribute("categoria", new Categoria()); // objeto para o form

        model.addAttribute("totalElements", categoriaPage.getTotalElements());
        model.addAttribute("startElement", currentPage * size + 1);
        model.addAttribute("endElement", currentPage * size + categoriaPage.getNumberOfElements());

        return "categoria/list";
    } 

    /*================================ Auxiliares ================================*/	
	@ModelAttribute
	public void addAttributes(ModelMap model) {
		model.addAttribute("tipos", TipoCategoria.values());
	}

}
