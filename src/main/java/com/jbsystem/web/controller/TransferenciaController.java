package com.jbsystem.web.controller;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.ui.ModelMap;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.ModelAndView;

import com.jbsystem.core.model.conta.Conta;
import com.jbsystem.core.model.dto.TransferenciaDTO;
import com.jbsystem.core.model.transferencia.Transferencia;
import com.jbsystem.core.service.core.ContaService;
import com.jbsystem.core.service.transferencia.TransferenciaService;

@Controller
@RequestMapping("/transferencias")
public class TransferenciaController {

    private final TransferenciaService service;
    private final ContaService contaService;

    public TransferenciaController(TransferenciaService service, ContaService contaService) {
        this.service = service;
        this.contaService = contaService;
    }

    // Página de listagem de transferências
    @GetMapping
    public String listarTransferencias(Model model) {
        List<Transferencia> transferencias = service.findAll();
        List<TransferenciaDTO> dtos = transferencias.stream()
            .map(TransferenciaDTO::new)
            .toList();
        // ModelAndView mv = new ModelAndView("transferencias/lista");
        // mv.addObject("transferencias", transferencias);   // O retorno deve ser um ModelAndView
        // model.addAttribute("transferencias", transferencias);
        model.addAttribute("transferencias", dtos);
        model.addAttribute("transferencia", new Transferencia());

        return "transferencia/list";
    }

    @GetMapping("/periodo")
    public String listarTransferencias(@RequestParam(value = "dataInicio", required = false) @DateTimeFormat(pattern = "yyyy-MM-dd") LocalDate dataInicio,
                                    @RequestParam(value = "dataFim", required = false) @DateTimeFormat(pattern = "yyyy-MM-dd") LocalDate dataFim,
                                    Model model) {

        List<Transferencia> transferencias = service.findByPeriodo(dataInicio, dataFim);

        List<TransferenciaDTO> dtos = transferencias.stream()
            .map(TransferenciaDTO::new)
            .toList();

        model.addAttribute("transferencias", dtos);
        model.addAttribute("transferencia", new Transferencia());
        model.addAttribute("dataInicio", dataInicio);
        model.addAttribute("dataFim", dataFim);

        return "transferencia/list";
    }


    // Ação para salvar a transferência
    @PostMapping("/salvar")
    public String salvarTransferencia(@RequestParam("data") String data,
                                      @RequestParam("valor") String valorStr, // <-- String, pois vem do formulário
                                      @RequestParam("contaOrigemId") Long contaOrigemId,
                                      @RequestParam("contaDestinoId") Long contaDestinoId,
                                      @RequestParam(value = "observacao", required = false) String observacao) {

        BigDecimal valor = new BigDecimal(valorStr.replace(",", "."));
        Conta contaOrigem = contaService.buscarPorId(contaOrigemId).orElseThrow();
        Conta contaDestino = contaService.buscarPorId(contaDestinoId).orElseThrow();

        service.registrarTransferencia(LocalDate.parse(data), valor, contaOrigem, contaDestino, observacao);

        // Redireciona para a mesma página, que já renderiza 
        return "redirect:/transferencias";
    }

    /*================================ Auxiliares ================================*/
    @ModelAttribute
    public void addAttributes(ModelMap model) {
        model.addAttribute("contas", contaService.listarTodas());
    }

}
