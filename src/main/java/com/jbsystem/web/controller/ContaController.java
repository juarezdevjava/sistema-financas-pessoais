package com.jbsystem.web.controller;

import java.beans.PropertyEditorSupport;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.validation.ObjectError;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import org.springframework.web.bind.WebDataBinder;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.InitBinder;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;

import com.jbsystem.core.model.conta.Cartao;
import com.jbsystem.core.model.conta.Conta;
import com.jbsystem.core.model.conta.ContaCorrente;
import com.jbsystem.core.model.conta.Investimento;
import com.jbsystem.core.model.dto.ContaDTO;
import com.jbsystem.core.service.core.ContaService;
import com.jbsystem.web.exception.custom.ResourseExistException;

import jakarta.validation.Valid;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@Controller
@RequestMapping("/contas")
public class ContaController {

    private ContaService service;

    public ContaController(ContaService service) {
        this.service = service;
    }

    @InitBinder
    public void initBinder(WebDataBinder binder) {
        binder.registerCustomEditor(BigDecimal.class, new PropertyEditorSupport() {
            @Override
            public void setAsText(String text) {
                if (text == null || text.trim().isEmpty()) {
                    setValue(null);
                } else {
                    setValue(new BigDecimal(text.replace(".", "").replace(",", ".")));
                }
            }
        });
    }


    @PostMapping("/saveCartao")
    public String saveCartao(@Valid @ModelAttribute Cartao cartao, 
        BindingResult result,
        Model model, 
        RedirectAttributes attr) {

        if (result.hasErrors()) {
            attr.addFlashAttribute("org.springframework.validation.BindingResult.cartao", result);
            attr.addFlashAttribute("cartao", cartao);
            attr.addFlashAttribute("openModal", true);
            attr.addFlashAttribute("activeTab", "cartao");

            return "redirect:/contas";
        }

        service.salvar(cartao);
        attr.addFlashAttribute("message", "Cartão salvo com sucesso!");
        return "redirect:/contas";
    }

    @PostMapping("/saveCorrente")
    public String saveCorrente(@Valid@ModelAttribute ContaCorrente corrente,
        BindingResult result,
        Model model, 
        RedirectAttributes attr) {

        if (result.hasErrors()) {
            // repassa o BindingResult e o objeto com os valores inválidos
            attr.addFlashAttribute("org.springframework.validation.BindingResult.contaCorrente", result);
            attr.addFlashAttribute("contaCorrente", corrente);
            attr.addFlashAttribute("openModal", true);
            attr.addFlashAttribute("activeTab", "corrente");
            return "redirect:/contas";
        }

        service.salvar(corrente);
        attr.addFlashAttribute("message", "Conta Corrente salva com sucesso!");
        return "redirect:/contas";
    }

    @PostMapping("/saveInvestimento")
    public String saveInvestimento(@Valid @ModelAttribute Investimento investimento, 
        BindingResult result, 
        Model model,
        RedirectAttributes attr) {

        if (result.hasErrors()) {
            attr.addFlashAttribute("org.springframework.validation.BindingResult.investimento", result);
            attr.addFlashAttribute("investimento", investimento);
            attr.addFlashAttribute("openModal", true);
            attr.addFlashAttribute("activeTab", "investimento");
            return "redirect:/contas";
        }

            service.salvar(investimento);
            attr.addFlashAttribute("message", "Investimento salvo com sucesso!");
            return "redirect:/contas";
        }

    // SALVAR NOVA CONTA (GENÉRICO)
    // @PostMapping("/save")
    // public String save(@RequestParam Map<String, String> payload, RedirectAttributes attr) {
    //     try {
    //         Conta conta = montarConta(payload);
    //         service.salvar(conta);
    //         attr.addFlashAttribute("message", "Conta salva com sucesso!");
    //     } catch (Exception e) {
    //         attr.addFlashAttribute("error", "Erro ao salvar conta: " + e.getMessage());
    //     }
    //     return "redirect:/contas";
    // }


    // @PostMapping("/save")
    // public String save(@Valid Conta conta,
    //     BindingResult result, Model model, RedirectAttributes attr) {

    //     if(result.hasErrors()) {
    //         // Mantém o objeto com erros e volta para a mesma página
    //         model.addAttribute("conta", conta);
    //         //model.addAttribute("contas", service.getAll(pageable)); // lista para tabela
    //         model.addAttribute("openModal", true); // força abrir modal novamente

    //         return "conta/list";
    //     }

    //     try {
    //         var contaExist = service.findByNome(conta.getNome());
    //         if(contaExist != null) {
    //             throw new ResourseExistException("Já existe uma conta com o nome: "+conta.getNome());
    //             // attr.addFlashAttribute("error", "Categoria ja cadastrada");
    //         }
    //         service.salvar(conta);
    //         attr.addFlashAttribute("message", "Conta salva com sucesso!");
    //     } catch (ResourseExistException e) {
    //         result.rejectValue("nome", e.getMessage(), e.getMessage());
    //         return "redirect:/contas/list";
    //     }catch (Exception e) {
	// 	    attr.addAttribute("message", e.getMessage());
	//     }    
            
    //     // service.salvar(conta);
    //     return "redirect:/contas";
    // }

    @GetMapping()
    public String listContas(
        @RequestParam(defaultValue = "0") int page,
        @RequestParam(defaultValue = "6") int size,
        // @RequestParam(value = "openModal", required = false) Boolean openModal,
        // @RequestParam(value = "activeTab", required = false) String activeTab,
        // @RequestParam(value = "error", required = false) String error,
        // @RequestParam(value = "message", required = false) String message,
        Model model) {

        Pageable pageable = PageRequest.of(page, size, Sort.by("nome"));
        Page<Conta> contaPage = service.getAll(pageable);

        int totalPages = contaPage.getTotalPages();
        int currentPage = contaPage.getNumber();

        List<Integer> pageNumbers = new ArrayList<>();
        if (totalPages > 0) {
            int window = 2; // páginas antes/depois da atual
            int start = Math.max(0, currentPage - window);
            int end = Math.min(totalPages - 1, currentPage + window);
            for (int i = start; i <= end; i++) {
                pageNumbers.add(i);
            }
        }

        // Converte cada Conta para ContaDTO
        List<ContaDTO> contaDTOs = contaPage.getContent().stream()
            .map(this::convertToDTO)
            .collect(Collectors.toList());

        // log.info("ContasDTOs: {}",
        //     contaDTOs);

        //  model.addAttribute("contas", contaPage.getContent().stream()
        //     .map(this::convertToDTO)
        //     .collect(Collectors.toList()));

        // model.addAttribute("contas", contaPage.getContent());
        model.addAttribute("contas", contaDTOs);
        model.addAttribute("contaPage", contaPage);
        model.addAttribute("pageNumbers", pageNumbers);
        model.addAttribute("totalPages", totalPages);
        model.addAttribute("currentPage", currentPage);
        model.addAttribute("size", size); // <- ESSENCIAL

        //model.addAttribute("openModal", false); // só true se houver erro de validação
        //model.addAttribute("conta", new Conta()); // objeto para o form

        model.addAttribute("totalElements", contaPage.getTotalElements());
        model.addAttribute("startElement", currentPage * size + 1);
        model.addAttribute("endElement", currentPage * size + contaPage.getNumberOfElements());


        // Se vieram do redirect, já estarão no model
        if (!model.containsAttribute("openModal")) {
            model.addAttribute("openModal", false);
        }
        if (!model.containsAttribute("activeTab")) {
            model.addAttribute("activeTab", "cartao");
        }

        // Objetos vazios para os forms
        // Só cria novos objetos se não vieram do redirect
        if (!model.containsAttribute("cartao")) {
            model.addAttribute("cartao", new Cartao());
        }
        if (!model.containsAttribute("contaCorrente")) {
            model.addAttribute("contaCorrente", new ContaCorrente());
        }
        if (!model.containsAttribute("investimento")) {
            model.addAttribute("investimento", new Investimento());
        }


        // repassa os flash attributes
        // model.addAttribute("openModal", openModal != null ? openModal : false);
        // model.addAttribute("activeTab", activeTab != null ? activeTab : "cartao");
        // model.addAttribute("error", error);
        // model.addAttribute("message", message);

        return "conta/list";
    }

    @PostMapping("/update")
    public String update(@ModelAttribute ContaDTO dto, RedirectAttributes attr) {
        try {
            Conta conta;
            switch (dto.getTipoConta().toUpperCase()) {
                case "CARTAO":
                    conta = new Cartao(dto.getNome(), dto.getSaldo(),
                                    Integer.parseInt(dto.getDiaFechamento()),
                                    Integer.parseInt(dto.getDiaVencimento()));
                    conta.setId(dto.getId());
                    break;
                case "INVESTIMENTO":
                    conta = new Investimento(dto.getNome(), dto.getSaldo(),
                                            dto.getTipoInvestimento(),
                                            new BigDecimal(dto.getRendimentoMensal()));
                    conta.setId(dto.getId());
                    break;
                case "CONTA_CORRENTE":
                    conta = new ContaCorrente(dto.getNome(), dto.getSaldo());
                    conta.setId(dto.getId());
                    break;
                default:
                    throw new IllegalArgumentException("Tipo de conta inválido");
            }
            service.salvar(conta);
            attr.addFlashAttribute("message", "Conta atualizada com sucesso!");
        } catch (Exception e) {
            attr.addFlashAttribute("error", "Erro ao atualizar conta: " + e.getMessage());
        }
        return "redirect:/contas";
    }


    // @PostMapping("/update")
    // public String update(@ModelAttribute Conta conta, RedirectAttributes attr) {

    //     System.out.println("Tipo da Conta: " + conta.getTipoConta()); // conta.getTipoConta();

    //     try {
    //         service.salvar(conta); // o save do JPA faz update se o ID já existe
    //         attr.addFlashAttribute("message", "Conta atualizada com sucesso!");
    //     } catch (Exception e) {
    //         attr.addFlashAttribute("error", "Erro ao atualizar conta: " + e.getMessage());
    //     }
    //     return "redirect:/contas";
    // }

    @PostMapping("/excluir/{id}")
    public String excluir(@PathVariable Long id, RedirectAttributes attr) {
        try {
            service.deletar(id);
            attr.addFlashAttribute("message", "Conta excluída com sucesso!");
        } catch (Exception e) {
            attr.addFlashAttribute("error", "Erro ao excluir conta: " + e.getMessage());
        }
        return "redirect:/contas";
    }

    private ContaDTO convertToDTO(Conta conta) {
        return new ContaDTO(conta);
    }


    // private ContaDTO convertToDTO(Conta conta) {
    //     ContaDTO dto = new ContaDTO();
    //     dto.setId(conta.getId());
    //     dto.setNome(conta.getNome());
    //     dto.setTipoConta(conta.getTipoConta().toUpperCase());
    //     dto.setSaldo(conta.getSaldo());

    //     if (conta instanceof Cartao) {
    //         Cartao cartao = (Cartao) conta;
    //         dto.setDiaFechamento(cartao.getDiaFechamento() != null ? cartao.getDiaFechamento().toString() : "");
    //         dto.setDiaVencimento(cartao.getDiaVencimento() != null ? cartao.getDiaVencimento().toString() : "");
    //     }
    //     if (conta instanceof Investimento) {
    //         Investimento inv = (Investimento) conta;
    //         dto.setTipoInvestimento(inv.getTipoInvestimento() != null ? inv.getTipoInvestimento() : "");
    //         dto.setRendimentoMensal(inv.getRendimentoMensal() != null ? inv.getRendimentoMensal().toString() : "");
    //     }

    //     if (conta instanceof ContaCorrente) {
    //         // Conta Corrente não tem atributos extras
    //     }

    //     // if (conta instanceof Cartao) {
    //     //     Cartao cartao = (Cartao) conta;
    //     //     dto.setDiaFechamento(String.valueOf(cartao.getDiaFechamento()));
    //     //     dto.setDiaVencimento(String.valueOf(cartao.getDiaVencimento()));
    //     // } else if (conta instanceof Investimento) {
    //     //     Investimento inv = (Investimento) conta;
    //     //     dto.setTipoInvestimento(inv.getTipoInvestimento());
    //     //     dto.setRendimentoMensal(String.valueOf(inv.getRendimentoMensal()));
    //     // } else if (conta instanceof ContaCorrente) {
    //     //     // Conta Corrente não tem atributos extras
    //     // }

    //     return dto;
    // }


    // MÉTODO AUXILIAR PARA INSTANCIAR A CONTA CORRETA
    // private Conta montarConta(Map<String, String> payload) {
    //     String tipoConta = payload.get("tipoConta");

    //     switch (tipoConta.toUpperCase()) {
    //         case "CONTA_CORRENTE":
    //             return new ContaCorrente(
    //                     payload.get("nome"),
    //                     new BigDecimal(payload.get("saldo"))
    //             );

    //         case "CARTAO":
    //             return new Cartao(
    //                     payload.get("nome"),
    //                     new BigDecimal(payload.get("saldo")),
    //                     Integer.parseInt(payload.get("diaFechamento")),
    //                     Integer.parseInt(payload.get("diaVencimento"))
    //             );

    //         case "INVESTIMENTO":
    //             return new Investimento(
    //                     payload.get("nome"),
    //                     new BigDecimal(payload.get("saldo")),
    //                     payload.get("tipoInvestimento"),
    //                     Double.parseDouble(payload.get("rendimentoMensal"))
    //             );

    //         default:
    //             throw new IllegalArgumentException("Tipo de conta inválido!");
    //     }
    // }

}
