package com.jbsystem.web.controller;

import java.text.NumberFormat;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.YearMonth;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Objects;
import java.util.stream.Collectors;

import org.springframework.beans.propertyeditors.CustomNumberEditor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.ui.ModelMap;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.WebDataBinder;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.InitBinder;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseBody;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.jbsystem.core.model.categoria.Categoria;
import com.jbsystem.core.model.lancamento.LancamentoCartao;  //com.jbsystem.core.model.lancamento
import com.jbsystem.core.model.conta.Cartao;
import com.jbsystem.core.model.conta.Conta;
import com.jbsystem.core.model.dto.FaturaDTO;
import com.jbsystem.core.model.dto.LancamentoDTO;
import com.jbsystem.core.model.enumeration.TipoInvestimento;
import com.jbsystem.core.model.lancamento.Lancamento;
import com.jbsystem.core.model.lancamento.LancamentoContaCorrente;
import com.jbsystem.core.model.lancamento.LancamentoInvestimento;
import com.jbsystem.core.service.cartao.LancamentoCartaoService;
import com.jbsystem.core.service.core.CategoriaService;
import com.jbsystem.core.service.core.ContaService;
import com.jbsystem.core.service.core.LancamentoService;

import jakarta.persistence.EntityNotFoundException;
import jakarta.validation.Valid;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@Controller
@RequestMapping("/lancamentos")
public class LancamentoController {

    private final LancamentoService service;
    private final CategoriaService categoriaService;
    private final ContaService contaService;
    private final LancamentoCartaoService cartaoService;

    public LancamentoController(LancamentoService service, 
        CategoriaService categoriaService, ContaService contaService,
        LancamentoCartaoService cartaoService) {
        this.service = service;
        this.categoriaService = categoriaService;
        this.contaService = contaService;
        this.cartaoService = cartaoService;
    }

    @InitBinder
    public void initBinder(WebDataBinder binder) {
        NumberFormat nf = NumberFormat.getInstance(new Locale("pt", "BR"));
        nf.setGroupingUsed(true);
        nf.setMinimumFractionDigits(2);
        nf.setMaximumFractionDigits(2);

        binder.registerCustomEditor(BigDecimal.class, new CustomNumberEditor(BigDecimal.class, nf, true));
    }

    @PostMapping("/saveCartao")
    public String saveCartao(@Valid @ModelAttribute LancamentoCartao cartao,
                             BindingResult result,
                             Model model,
                             RedirectAttributes attr) {

        if (result.hasErrors()) {
            attr.addFlashAttribute("org.springframework.validation.BindingResult.lancamentoCartao", result);
            attr.addFlashAttribute("lancamentoCartao", cartao);
            attr.addFlashAttribute("openModal", true);
            attr.addFlashAttribute("activeTab", "cartao");
            return "redirect:/lancamentos";
        }

        // service.salvar(cartao);
        cartaoService.salvarComParcelas(cartao);
        attr.addFlashAttribute("message", "Lançamento de Cartão salvo com sucesso!");
        return "redirect:/lancamentos";
    }

    @PostMapping("/saveCorrente")
    public String saveCorrente(@Valid @ModelAttribute LancamentoContaCorrente corrente,
                               BindingResult result,
                               Model model,
                               RedirectAttributes attr) {

        if (result.hasErrors()) {
            attr.addFlashAttribute("org.springframework.validation.BindingResult.lancamentoContaCorrente", result);
            attr.addFlashAttribute("lancamentoContaCorrente", corrente);
            attr.addFlashAttribute("openModal", true);
            attr.addFlashAttribute("activeTab", "corrente");
            return "redirect:/lancamentos";
        }

        service.salvar(corrente);
        attr.addFlashAttribute("message", "Lançamento de Conta Corrente salvo com sucesso!");
        return "redirect:/lancamentos";
    }

    @PostMapping("/saveInvestimento")
    public String saveInvestimento(@Valid @ModelAttribute LancamentoInvestimento investimento,
                                   BindingResult result,
                                   Model model,
                                   RedirectAttributes attr) {

        if (result.hasErrors()) {
            attr.addFlashAttribute("org.springframework.validation.BindingResult.lancamentoInvestimento", result);
            attr.addFlashAttribute("lancamentoInvestimento", investimento);
            attr.addFlashAttribute("openModal", true);
            attr.addFlashAttribute("activeTab", "investimento");
            return "redirect:/lancamentos";
        }

        service.salvar(investimento);
        attr.addFlashAttribute("message", "Lançamento de Investimento salvo com sucesso!");
        return "redirect:/lancamentos";
    }

    @GetMapping
    public String listLancamentos(@RequestParam(defaultValue = "0") int page,
                                  @RequestParam(defaultValue = "6") int size,
                                  @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate dataInicio,
                                  @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate dataFim,
                                  @RequestParam(required = false) String texto,
                                  Model model) {

        Pageable pageable = PageRequest.of(page, size, Sort.by("dataLancamento").descending());
        // Page<Lancamento> lancamentoPage = service.getAll(pageable);
        Page<Lancamento> lancamentoPage;

        // Se filtros foram informados, usa o método filtrar
        if (dataInicio != null || dataFim != null || (texto != null && !texto.isEmpty())) {
            List<Lancamento> filtrados = service.filtrar(dataInicio, dataFim, texto);
            // Paginação manual a partir da lista filtrada
            int start = (int) pageable.getOffset();
            int end = Math.min((start + pageable.getPageSize()), filtrados.size());
            List<Lancamento> subList = filtrados.subList(start, end);
            lancamentoPage = new PageImpl<>(subList, pageable, filtrados.size());
        } else {
            lancamentoPage = service.getAll(pageable);
        }

        List<LancamentoDTO> lancamentoDTOs = lancamentoPage.getContent().stream()
            .map(l -> convertToDTO(l))   // aqui chamamos o método corretamente
            .collect(Collectors.toList());

        model.addAttribute("lancamentos", lancamentoDTOs);
        model.addAttribute("lancamentoPage", lancamentoPage);

        // Paginação
        int totalPages = lancamentoPage.getTotalPages();
        int currentPage = lancamentoPage.getNumber();
        List<Integer> pageNumbers = new ArrayList<>();

        if (totalPages > 0) {
            int window = 2;
            int start = Math.max(0, currentPage - window);
            int end = Math.min(totalPages - 1, currentPage + window);
            for (int i = start; i <= end; i++) {
                pageNumbers.add(i);
            }
        }

        model.addAttribute("pageNumbers", pageNumbers);
        model.addAttribute("totalPages", totalPages);
        model.addAttribute("currentPage", currentPage);
        model.addAttribute("size", size);
        model.addAttribute("totalElements", lancamentoPage.getTotalElements());
        model.addAttribute("startElement", currentPage * size + 1);
        model.addAttribute("endElement", currentPage * size + lancamentoPage.getNumberOfElements());

        // Atributos auxiliares
        if (!model.containsAttribute("openModal")) {
            model.addAttribute("openModal", false);
        }
        if (!model.containsAttribute("activeTab")) {
            model.addAttribute("activeTab", "cartao");
        }

        if (!model.containsAttribute("lancamentoCartao")) {
            model.addAttribute("lancamentoCartao", new LancamentoCartao());
        }
        if (!model.containsAttribute("lancamentoContaCorrente")) {
            model.addAttribute("lancamentoContaCorrente", new LancamentoContaCorrente());
        }
        if (!model.containsAttribute("lancamentoInvestimento")) {
            model.addAttribute("lancamentoInvestimento", new LancamentoInvestimento());
        }


        return "lancamento/list";
    }

    @PostMapping("/update")
    public String update(@ModelAttribute LancamentoDTO dto, RedirectAttributes attr) {
        // log.info("Entrou no controller UPDATE");
        // log.info("LancamentoDTO: " + dto);
        try {
            // Monta entidade a partir do DTO
            Lancamento lancamento = dtoToEntity(dto);
            // log.info("Aturalizando Lancamento:  lancamento={}" + lancamento);
            // Lancamento lancamento = convertToEntityForUpdate(dto);
            // System.out.println("******lancamento: ********"+lancamento);
            service.atualizar(lancamento.getId(), lancamento);
            attr.addFlashAttribute("message", "Lançamento atualizado com sucesso!");
        } catch (Exception e) {
            attr.addFlashAttribute("error", "Erro ao atualizar lançamento: " + e.getMessage());
        }
        return "redirect:/lancamentos";
    }

    @PostMapping("/excluir/{id}")
    public String excluir(@PathVariable Integer id, RedirectAttributes attr) {
        try {
            service.deletar(id);
            attr.addFlashAttribute("message", "Lançamento excluído com sucesso!");
        } catch (Exception e) {
            attr.addFlashAttribute("error", "Erro ao excluir lançamento: " + e.getMessage());
        }
        return "redirect:/lancamentos";
    }

    @GetMapping("/anosDisponiveis")
    @ResponseBody
    public List<Integer> getAnosDisponiveis(@RequestParam Long cartaoId) {
        List<FaturaDTO> faturas = cartaoService.gerarRelatorioFaturas(
            (Cartao) contaService.buscarPorId(cartaoId)
                .orElseThrow(() -> new IllegalArgumentException("Cartão não encontrado"))
        );

        return faturas.stream()
            .map(f -> f.getMesAno().getYear())
            .distinct()
            .sorted()
            .collect(Collectors.toList());
    }

    @GetMapping("/mesesDisponiveis")
    @ResponseBody
    public List<Integer> getMesesDisponiveis(@RequestParam Long cartaoId,
                                            @RequestParam Integer ano) {
        List<FaturaDTO> faturas = cartaoService.gerarRelatorioFaturas(
            (Cartao) contaService.buscarPorId(cartaoId)
                .orElseThrow(() -> new IllegalArgumentException("Cartão não encontrado"))
        );

        return faturas.stream()
            .filter(f -> f.getMesAno().getYear() == ano)
            .map(f -> f.getMesAno().getMonthValue())
            .distinct()
            .sorted()
            .collect(Collectors.toList());
    }

    @PostMapping("/cartao/pagarFatura")
    @ResponseBody // garante que o retorno seja enviado como resposta HTTP
    public ResponseEntity<Void> pagarFatura(
            @RequestParam Long cartaoId,
            @RequestParam int ano,
            @RequestParam int mes,
            @RequestParam Long contaOrigemId) {

        // Cartao cartao = (Cartao) contaService.buscarPorId(cartaoId)
        //     .orElseThrow(() -> new IllegalArgumentException("Cartão não encontrado"));
        Cartao cartao = (Cartao) contaService.buscarPorId(cartaoId)
            .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Cartão não encontrado"));

        Conta contaOrigem = contaService.buscarPorId(contaOrigemId)
            .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Conta origem não encontrada"));

        // cartaoService.pagarFatura(cartao, YearMonth.of(ano, mes));
        cartaoService.pagarFatura(cartao, YearMonth.of(ano, mes), contaOrigem);

        return ResponseEntity.ok().build();
    }

    @GetMapping("/relatorioFaturas")
    public String relatorioFaturas(@RequestParam(required = false) Long cartaoId,
                                   @RequestParam(required = false) Integer ano,
                                   @RequestParam(required = false) Integer mesInicio,
                                   @RequestParam(required = false) Integer mesFim, 
                                   Model model) throws JsonProcessingException {

        // Carrega todos os cartões para o dropdown
        // Busca todas as contas e filtra apenas os cartões
        List<Cartao> cartoes = contaService.listarTodas().stream()
            .filter(c -> c instanceof Cartao)
            .map(c -> (Cartao) c)
            .collect(Collectors.toList());

        model.addAttribute("cartoes", cartoes);    

        if (cartaoId == null) {
            // Se não passar o parâmetro, mostra uma mensagem amigável
            model.addAttribute("error", "É necessário informar o ID do cartão para gerar o relatório.");
            model.addAttribute("lancamentoCartao", new LancamentoCartao()); // evita null na view
            return "lancamento/relatorioFaturas"; 
        }

        // Busca o lançamento do cartão pelo ID
        Conta conta = contaService.buscarPorId(cartaoId)
            .orElseThrow(() -> new IllegalArgumentException("Conta não encontrada"));

        if (!(conta instanceof Cartao)) {
            throw new IllegalArgumentException("A conta informada não é um cartão");
        }

        // LancamentoCartao cartaoSelecionado = (LancamentoCartao) conta;
        Cartao cartaoSelecionado = (Cartao) conta;
 
        // Gera o relatório de faturas com o campo pagado preenchido
        List<FaturaDTO> faturas = cartaoService.gerarRelatorioFaturas(cartaoSelecionado);

        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("MM/yyyy");

        // Aplica filtros
        if (ano != null) {
            faturas = faturas.stream()
                .filter(f -> f.getMesAno().getYear() == ano)
                .collect(Collectors.toList());
        }

        if (mesInicio != null && mesFim != null) {
            faturas = faturas.stream()
                .filter(f -> f.getMesAno().getMonthValue() >= mesInicio &&
                            f.getMesAno().getMonthValue() <= mesFim)
                .collect(Collectors.toList());
        }

        // Anos disponíveis
        List<Integer> anosDisponiveis = faturas.stream()
            .map(f -> f.getMesAno().getYear())
            .distinct()
            .sorted()
            .collect(Collectors.toList());

        model.addAttribute("anosDisponiveis", anosDisponiveis);


        // Labels (mesAno) e valores (valorTotal)
        List<String> labels = faturas.stream()
            .map(f -> f.getMesAno().format(formatter))
            .collect(Collectors.toList());

        List<BigDecimal> valores = faturas.stream()
            .map(FaturaDTO::getValorTotal)
            .collect(Collectors.toList());

        // ObjectMapper mapper = new ObjectMapper();
        // String labelsJson = mapper.writeValueAsString(labels);
        // String valoresJson = mapper.writeValueAsString(valores);
        model.addAttribute("labels", labels);
        model.addAttribute("valores", valores);

        // Adiciona ao modelo para a view
        model.addAttribute("faturas", faturas);
        model.addAttribute("cartaoId", cartaoId); // 🔑 importante!
        model.addAttribute("cartaoSelecionado", cartaoSelecionado); // 🔹adiciona o objeto ao modelo
        model.addAttribute("labels", labels);
        model.addAttribute("valores", valores);
        // model.addAttribute("labelsJson", labelsJson);
        // model.addAttribute("valoresJson", valoresJson);
        
        // Retorna a view (Thymeleaf: src/main/resources/templates/lancamento/relatorioFaturas.html)
        return "lancamento/relatorioFaturas";
    }


    // Conversão Entidade -> DTO
    private LancamentoDTO convertToDTO(Lancamento lancamento) {
        return new LancamentoDTO(lancamento);
    }

    private Lancamento convertToEntityForUpdate(LancamentoDTO dto) {
    
        String tipo = dto.getTipoLancamento() != null 
            ? dto.getTipoLancamento().trim().replaceAll("\\s+", "").toUpperCase() 
            : "";

        switch (tipo) {
            case "CARTAO":
                System.out.println(">>> Entrou no case CARTAO");
                LancamentoCartao cartao = (LancamentoCartao) service.getById(dto.getId())
                .orElseThrow(() -> new IllegalArgumentException("Cartão não encontrado"));
                cartao.setDescricao(dto.getDescricao());
                cartao.setValor(dto.getValor());
                cartao.setDataLancamento(LocalDate.parse(dto.getDataLancamento()));
                cartao.setObservacao(dto.getObservacao());
                // cartao.setDataVencimento(dto.getDataVencimento() != null && !dto.getDataVencimento().isEmpty()
                //     ? LocalDate.parse(dto.getDataVencimento())
                //     : null);
               
                cartao.setQuantidadeParcela(
                    dto.getQuantidadeParcela() != null && !dto.getQuantidadeParcela().isBlank()
                        ? Integer.parseInt(dto.getQuantidadeParcela())
                        : null
                );
                // cartao.setQuantidadeParcela(dto.getQuantidadeParcela() != null ? Integer.parseInt(dto.getQuantidadeParcela()) : null);
                
                // cartao.setParcelaAtual(
                //     dto.getParcelaAtual() != null && !dto.getParcelaAtual().isBlank()
                //         ? Integer.parseInt(dto.getParcelaAtual())
                //         : null
                // );
                cartao.setParcelaAtual(dto.getParcelaAtual());
                cartao.setPago("true".equals(dto.getPago())); // garante true/false
                // cartao.setPago(dto.getPago() != null ? Boolean.parseBoolean(dto.getPago()) : null);
                // Inserindo categoria e conta
                aplicarCategoriaEConta(cartao, dto);
                return cartao;
                
                case "CONTA_CORRENTE":
                    LancamentoContaCorrente corrente = (LancamentoContaCorrente) service.getById(dto.getId())
                    .orElseThrow(() -> new IllegalArgumentException("Conta Corrente não encontrada"));
                    corrente.setDescricao(dto.getDescricao());
                    corrente.setValor(dto.getValor());
                    corrente.setDataLancamento(LocalDate.parse(dto.getDataLancamento()));
                    corrente.setObservacao(dto.getObservacao());
                    // corrente.setDataVencimento(dto.getDataVencimento() != null && !dto.getDataVencimento().isEmpty()
                    //     ? LocalDate.parse(dto.getDataVencimento())
                    //     : null);
                    corrente.setPago(dto.getPago() != null ? Boolean.parseBoolean(dto.getPago()) : null);
                    // Inserindo categoria e conta
                aplicarCategoriaEConta(corrente, dto);
                return corrente;

            case "INVESTIMENTO":
                LancamentoInvestimento inv = (LancamentoInvestimento) service.getById(dto.getId())
                    .orElseThrow(() -> new IllegalArgumentException("Investimento não encontrado"));
                inv.setDescricao(dto.getDescricao());
                inv.setValor(dto.getValor());
                inv.setDataLancamento(LocalDate.parse(dto.getDataLancamento()));
                inv.setObservacao(dto.getObservacao());
                inv.setTipoInvestimento(dto.getTipoInvestimento() != null && !dto.getTipoInvestimento().isEmpty()
                    ? TipoInvestimento.valueOf(dto.getTipoInvestimento())
                    : null);
                // Inserindo categoria e conta
                aplicarCategoriaEConta(inv, dto);
                return inv;

            default:
                throw new IllegalArgumentException("Tipo de lançamento inválido");
        }
    }

    private void aplicarCategoriaEConta(Lancamento lancamento, LancamentoDTO dto) {

        if (dto.getCategoriaId() != null) {
            Categoria categoria = categoriaService.getById(dto.getCategoriaId())
                .orElseThrow(() -> new IllegalArgumentException("Conta não encontrada"));;
            if (categoria == null) {
                throw new IllegalArgumentException("Categoria não encontrada");
            }
            lancamento.setCategoria(categoria);
        }

        if (dto.getContaId() != null) {
            Conta conta = contaService.buscarPorId(dto.getContaId())
                .orElseThrow(() -> new IllegalArgumentException("Conta não encontrada"));
            lancamento.setConta(conta);
        }

        // Categoria categoria = categoriaService.getById(dto.getCategoriaId());
        // if (categoria == null) {
        //     throw new IllegalArgumentException("Categoria não encontrada");
        // }
        // lancamento.setCategoria(categoria);

        // if (dto.getContaId() != null) {
        //     Conta conta = contaService.buscarPorId(dto.getContaId())
        //         .orElseThrow(() -> new IllegalArgumentException("Conta não encontrada"));
        //     lancamento.setConta(conta);
        // }
    }


    private Lancamento dtoToEntity(LancamentoDTO dto) {
        Categoria categoria = categoriaService.getById(dto.getCategoriaId())
            .orElseThrow(() -> new EntityNotFoundException("Categoria não encontrada"));
        Conta conta = contaService.buscarPorId(dto.getContaId())
            .orElseThrow(() -> new EntityNotFoundException("Conta não encontrada"));

        Lancamento lancamento;
        switch (dto.getTipoLancamento().toUpperCase()) {
            case "CONTA_CORRENTE":
                LancamentoContaCorrente corrente = new LancamentoContaCorrente();
                corrente.setPago("on".equalsIgnoreCase(dto.getPago()) || "true".equalsIgnoreCase(dto.getPago()));
                lancamento = corrente;
                break;
            case "INVESTIMENTO":
                LancamentoInvestimento investimento = new LancamentoInvestimento();
                investimento.setTipoInvestimento(dto.getTipoInvestimento() != null ? 
                    TipoInvestimento.valueOf(dto.getTipoInvestimento()) : null);
                lancamento = investimento;
                break;
            case "CARTAO":
                LancamentoCartao cartao = new LancamentoCartao();
                cartao.setQuantidadeParcela(dto.getQuantidadeParcela() != null ? Integer.valueOf(dto.getQuantidadeParcela()) : null);
                cartao.setParcelaAtual(dto.getParcelaAtual());
                cartao.setPago("on".equalsIgnoreCase(dto.getPago()) || "true".equalsIgnoreCase(dto.getPago()));
                // campo novo incluído
                if (dto.getContaId() != null) {
                    cartao.setContaPagadoraId(dto.getContaId());
                }
                lancamento = cartao;
                break;
            default:
                lancamento = new LancamentoContaCorrente(); // fallback
        }

        lancamento.setId(dto.getId());
        lancamento.setDescricao(dto.getDescricao());
        lancamento.setValor(dto.getValor());

        if (dto.getDataLancamento() != null && !dto.getDataLancamento().isEmpty()) {
            try {
                lancamento.setDataLancamento(LocalDate.parse(dto.getDataLancamento(), DateTimeFormatter.ofPattern("yyyy-MM-dd")));
            } catch (DateTimeParseException e) {
                lancamento.setDataLancamento(LocalDate.parse(dto.getDataLancamento(), DateTimeFormatter.ofPattern("dd/MM/yyyy")));
            }
        }

        lancamento.setObservacao(dto.getObservacao());
        lancamento.setCategoria(categoria);
        lancamento.setConta(conta);

        return lancamento;
    }

    // private Lancamento dtoToEntity(LancamentoDTO dto) {
    //     Categoria categoria = categoriaService.getById(dto.getCategoriaId())
    //         .orElseThrow(() -> new EntityNotFoundException("Categoria não encontrada"));
    //     Conta conta = contaService.buscarPorId(dto.getContaId())
    //         .orElseThrow(() -> new EntityNotFoundException("Conta não encontrada"));

    //     Lancamento lancamento;
    //     switch (dto.getTipoLancamento().toUpperCase()) {
    //         case "CONTA_CORRENTE":
    //             LancamentoContaCorrente corrente = new LancamentoContaCorrente();
    //             corrente.setPago(dto.getPago() != null ? Boolean.valueOf(dto.getPago()) : null);
    //             lancamento = corrente;
    //             break;
    //         case "INVESTIMENTO":
    //             LancamentoInvestimento investimento = new LancamentoInvestimento();
    //             investimento.setTipoInvestimento(dto.getTipoInvestimento() != null 
    //                 ? TipoInvestimento.valueOf(dto.getTipoInvestimento()) : null);
    //             lancamento = investimento;
    //             break;
    //         default:
    //             // fallback genérico
    //             lancamento = new LancamentoContaCorrente();
    //     }

    //     lancamento.setId(dto.getId());
    //     lancamento.setDescricao(dto.getDescricao());
    //     lancamento.setValor(dto.getValor());
    //     // lancamento.setDataLancamento(LocalDate.parse(dto.getDataLancamento));
    //     lancamento.setDataLancamento(LocalDate.parse(dto.getDataLancamento()));
    //     lancamento.setObservacao(dto.getObservacao());
    //     lancamento.setCategoria(categoria);
    //     lancamento.setConta(conta);

    //     return lancamento;
    // }

    // Conversão DTO -> Entidade
    // private Lancamento convertToEntity(LancamentoDTO dto) {
    //     switch (dto.getTipoLancamento().toUpperCase()) {
    //         case "CARTAO":
    //             LancamentoCartao cartao = new LancamentoCartao();
    //             cartao.setId(dto.getId());
    //             cartao.setDescricao(dto.getDescricao());
    //             cartao.setValor(dto.getValor());
    //             cartao.setDataLancamento(LocalDate.parse(dto.getDataLancamento()));
    //             cartao.setObservacao(dto.getObservacao());
    //             // cartao.setDataVencimento(dto.getDataVencimento() != null && !dto.getDataVencimento().isEmpty()
    //             //     ? LocalDate.parse(dto.getDataVencimento())
    //             //     : null);
    //             cartao.setQuantidadeParcela(dto.getQuantidadeParcela() != null ? Integer.parseInt(dto.getQuantidadeParcela()) : null);
    //             // cartao.setParcelaAtual(dto.getParcelaAtual() != null ? Integer.parseInt(dto.getParcelaAtual()) : null);
    //             cartao.setParcelaAtual(dto.getParcelaAtual());
    //             cartao.setPago(dto.getPago() != null ? Boolean.parseBoolean(dto.getPago()) : null);
    //             return cartao;

    //         case "CONTA_CORRENTE":
    //             LancamentoContaCorrente corrente = new LancamentoContaCorrente();
    //             corrente.setId(dto.getId());
    //             corrente.setDescricao(dto.getDescricao());
    //             corrente.setValor(dto.getValor());
    //             corrente.setDataLancamento(LocalDate.parse(dto.getDataLancamento()));
    //             corrente.setObservacao(dto.getObservacao());
    //             // corrente.setDataVencimento(dto.getDataVencimento() != null && !dto.getDataVencimento().isEmpty()
    //             //     ? LocalDate.parse(dto.getDataVencimento())
    //             //     : null);
    //             corrente.setPago(dto.getPago() != null ? Boolean.parseBoolean(dto.getPago()) : null);
    //             return corrente;

    //         case "INVESTIMENTO":
    //             LancamentoInvestimento inv = new LancamentoInvestimento();
    //             inv.setId(dto.getId());
    //             inv.setDescricao(dto.getDescricao());
    //             inv.setValor(dto.getValor());
    //             inv.setDataLancamento(LocalDate.parse(dto.getDataLancamento()));
    //             inv.setObservacao(dto.getObservacao());
    //             inv.setTipoInvestimento(dto.getTipoInvestimento() != null && !dto.getTipoInvestimento().isEmpty()
    //                 ? TipoInvestimento.valueOf(dto.getTipoInvestimento())
    //                 : null);
    //             return inv;

    //         default:
    //             throw new IllegalArgumentException("Tipo de lançamento inválido");
    //     }
    // }

    /*================================ Auxiliares ================================*/	
    @ModelAttribute
    public void addAttributes(ModelMap model) {
        model.addAttribute("tipos", TipoInvestimento.values());
        model.addAttribute("categorias", categoriaService.getAll()); 
        model.addAttribute("contas", contaService.listarTodas());
    }
}
