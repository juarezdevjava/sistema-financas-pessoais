package com.jbsystem.core.service.cartao.impl;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.YearMonth;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import org.springframework.stereotype.Service;

import com.jbsystem.core.model.categoria.Categoria;
import com.jbsystem.core.model.conta.Cartao;
import com.jbsystem.core.model.conta.Conta;
// import com.jbsystem.core.model.conta.Cartao;
import com.jbsystem.core.model.dto.FaturaDTO;
import com.jbsystem.core.model.enumeration.TipoCategoria;
import com.jbsystem.core.model.lancamento.Lancamento;
import com.jbsystem.core.model.lancamento.LancamentoCartao;
import com.jbsystem.core.model.lancamento.LancamentoContaCorrente;
import com.jbsystem.core.repository.LancamentoCartaoRepository;
import com.jbsystem.core.repository.LancamentoRepository;
import com.jbsystem.core.service.cartao.LancamentoCartaoService;
import com.jbsystem.core.service.core.CategoriaService;
import com.jbsystem.core.service.core.LancamentoService;

import jakarta.transaction.Transactional;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@Service
public class LancamentoCartaoServiceImpl implements LancamentoCartaoService {

    private final LancamentoCartaoRepository repository;
    private final LancamentoService lancamentoService;
    private final CategoriaService categoriaService;

    public LancamentoCartaoServiceImpl(LancamentoCartaoRepository repository, 
        LancamentoService lancamentoService, 
        CategoriaService categoriaService) {

        this.repository = repository;
        this.lancamentoService = lancamentoService;
        this.categoriaService = categoriaService;
    }

    @Override
    @Transactional
    public LancamentoCartao salvarComParcelas(LancamentoCartao cartao) {

        // log.info("Salvando lançamento de cartão: descrição={}, valor={}, parcelas={}",
        //      cartao.getDescricao(), cartao.getValor(), cartao.getQuantidadeParcela());

        if (cartao.getQuantidadeParcela() == null || cartao.getQuantidadeParcela() <= 1) {
            cartao.getConta().setSaldo(cartao.getConta().getSaldo().subtract(cartao.getValor()));
            // log.debug("Lançamento sem parcelas. Novo saldo da conta={} ", cartao.getConta().getSaldo());
            return repository.save(cartao);
        }

        BigDecimal valorParcela = cartao.getValor()
            .divide(BigDecimal.valueOf(cartao.getQuantidadeParcela()), RoundingMode.HALF_UP);
        // log.info("Valor de cada parcela calculado: {}", valorParcela);

        LocalDate dataBase = cartao.getDataLancamento();
        Cartao contaCartao = (Cartao) cartao.getConta();
        int diaFechamento = contaCartao.getDiaFechamento();
        // int diaVencimento = contaCartao.getDiaVencimento();

        // Se a compra foi feita até o fechamento, primeira parcela já no mês atual
        if (dataBase.getDayOfMonth() <= diaFechamento) {
            // mesma fatura ? vencimento do mês atual
            dataBase = dataBase.withDayOfMonth(contaCartao.getDiaVencimento());
            log.info("mesma fatura ? vencimento do mês atual, database={}", dataBase);
        } else {
            // próxima fatura ? vencimento do mês seguinte
            dataBase = dataBase.plusMonths(1).withDayOfMonth(contaCartao.getDiaVencimento());
            log.info("próxima fatura ? vencimento do mês seguinte, , database={}", dataBase);
        }

        for (int i = 1; i <= cartao.getQuantidadeParcela(); i++) {
            LancamentoCartao parcela = new LancamentoCartao();
            parcela.setDescricao(cartao.getDescricao());
            parcela.setValor(valorParcela);

            if (i == 1) {
                // Primeira parcela = data da compra
                parcela.setDataLancamento(cartao.getDataLancamento());
                // parcela.setDataLancamento(dataBase);
            } else {
                // Demais parcelas = mesmo dia da compra nos meses seguintes
                dataBase = dataBase.plusMonths(1).withDayOfMonth(cartao.getDataLancamento().getDayOfMonth());
                parcela.setDataLancamento(dataBase);
            }

            //parcela.setDataLancamento(dataBase);
            //parcela.setDataLancamento(dataBase.withDayOfMonth(contaCartao.getDiaVencimento()));
            parcela.setCategoria(cartao.getCategoria());
            parcela.setConta(cartao.getConta());
            parcela.setQuantidadeParcela(cartao.getQuantidadeParcela());
            parcela.setParcelaAtual(i + " de " + cartao.getQuantidadeParcela());
            parcela.setObservacao(cartao.getObservacao());
            parcela.setPago(false);

            repository.save(parcela);

            cartao.getConta().setSaldo(cartao.getConta().getSaldo().subtract(parcela.getValor()));
            // log.debug("Parcela {} salva. Saldo atualizado={}", i, cartao.getConta().getSaldo());
            
            // próxima parcela ? mês seguinte
            // dataBase = dataBase.plusMonths(1).withDayOfMonth(contaCartao.getDiaVencimento());
            // dataBase = dataBase.plusMonths(1);
        }

        return cartao;
    }

    @Override
    public List<FaturaDTO> gerarRelatorioFaturas(Cartao cartao) {
        List<LancamentoCartao> lancamentos = repository.findByConta(cartao);

        Map<YearMonth, BigDecimal> faturas = lancamentos.stream()
            .collect(Collectors.groupingBy(
                l -> calcularMesFatura(l, cartao),
                Collectors.mapping(LancamentoCartao::getValor,
                    Collectors.reducing(BigDecimal.ZERO, BigDecimal::add))
            ));


        // Map<YearMonth, BigDecimal> faturas = lancamentos.stream()
        //     .collect(Collectors.groupingBy(
        //         l -> YearMonth.from(l.getDataLancamento()),
        //         Collectors.mapping(LancamentoCartao::getValor,
        //             Collectors.reducing(BigDecimal.ZERO, BigDecimal::add))
        //     ));

        return faturas.entrySet().stream()
            .map(entry -> {
                YearMonth mesAno = entry.getKey();
                BigDecimal valorTotal = entry.getValue();

                boolean paga = lancamentos.stream()
                    .filter(l -> calcularMesFatura(l, cartao).equals(mesAno))
                    .noneMatch(l -> !l.getPago());

                // boolean paga = lancamentos.stream()
                //     .filter(l -> calcularMesFatura(l, cartao).equals(mesAno))
                //     .allMatch(LancamentoCartao::getPago);
                // boolean paga = lancamentos.stream()
                //     .filter(l -> YearMonth.from(l.getDataLancamento()).equals(mesAno))
                //     .allMatch(LancamentoCartao::getPago);

                return new FaturaDTO(mesAno, valorTotal, paga);
            })
            .sorted(Comparator.comparing(FaturaDTO::getMesAno))
            .collect(Collectors.toList());
    }
    
    @Transactional
    @Override
    public void pagarFatura(Cartao cartao, YearMonth mesAno, Conta contaOrigem) {
        // 1. Buscar lançamentos da fatura
        List<LancamentoCartao> lancamentos = repository.findByConta(cartao).stream()
            .filter(l -> calcularMesFatura(l, cartao).equals(mesAno))
            .collect(Collectors.toList());

        if (lancamentos.isEmpty()) {
            throw new IllegalArgumentException("Nenhum lançamento encontrado para a fatura " + mesAno);
        }

        // 2. Marcar lançamentos como pagos
        for (LancamentoCartao lancamento : lancamentos) {
            lancamento.setPago(true);
            lancamento.setContaPagadoraId(contaOrigem.getId()); // registra apenas o id
            repository.save(lancamento);
        }

        // 3. Calcular valor total da fatura
        BigDecimal valorTotal = lancamentos.stream()
            .map(LancamentoCartao::getValor)
            .reduce(BigDecimal.ZERO, BigDecimal::add);

        // Recupera ou cria categoria padrão
        Categoria categoriaPagamento = categoriaService.buscarOuCriarCategoria(
            "Pagamento de Fatura", 
            TipoCategoria.DESPESA
        );

        // 5. Criar lançamento de débito na conta origem
        LancamentoContaCorrente debito = new LancamentoContaCorrente();
        debito.setConta(contaOrigem);
        debito.setDescricao("Fatura cartão " + cartao.getNome() + " - " + mesAno);
        debito.setObservacao("Pagamento fatura cartão " + cartao.getNome() + " - " + mesAno);
        // debito.setValor(valorTotal.negate()); // saída
        debito.setValor(valorTotal);
        debito.setDataLancamento(LocalDate.now());
        debito.setCategoria(categoriaPagamento); // categoria já é DESPESA
        debito.setPago(true);
        lancamentoService.salvar(debito);

        // ❌ NÃO precisa fazer contaOrigem.setSaldo(...)
        //contaOrigem.setSaldo(contaOrigem.getSaldo().subtract(valorTotal));

        // //6. Criar lançamento de crédito no cartão
        // LancamentoCartao credito = new LancamentoCartao();
        // credito.setConta(cartao);
        // credito.setDescricao("Quitação fatura " + mesAno);
        // credito.setValor(valorTotal); // entrada sempre positivo
        // credito.setDataLancamento(LocalDate.now());
        // credito.setCategoria(categoriaPagamento); // categoria já é RECEITA
        // credito.setPago(true);
        // repository.save(credito);

        cartao.setSaldo(cartao.getSaldo().add(valorTotal));

        // log.info("Fatura {} paga. Valor={} debitado da conta {} e creditado no cartão {}",
        //     mesAno, valorTotal, contaOrigem.getNome(), cartao.getNome());

        // log.info("Cartão {} atualizado. Saldo={}", cartao.getNome(), cartao.getSaldo());
        // log.info("Conta {} atualizada. Saldo={}", contaOrigem.getNome(), contaOrigem.getSaldo());
    }

    // @Override
    // @Transactional
    // public void pagarFatura(Cartao cartao, YearMonth mesAno) {
    //     List<LancamentoCartao> lancamentos = repository.findByConta(cartao).stream()
    //         .filter(l -> calcularMesFatura(l, cartao).equals(mesAno))
    //         .collect(Collectors.toList());
    //     // List<LancamentoCartao> lancamentos = repository.findByConta(cartao).stream()
    //     //     .filter(l -> YearMonth.from(l.getDataLancamento()).equals(mesAno))
    //     //     .collect(Collectors.toList());

    //     for (LancamentoCartao lancamento : lancamentos) {
    //         lancamento.setPago(true);
    //         repository.save(lancamento);
    //     }

    //     BigDecimal valorTotal = lancamentos.stream()
    //         .map(LancamentoCartao::getValor)
    //         .reduce(BigDecimal.ZERO, BigDecimal::add);

    //     cartao.setSaldo(cartao.getSaldo().add(valorTotal));
    //     // cartaoRepository.save(cartao); // se tiver repositório de Cartao
    // }


    private YearMonth calcularMesFatura(LancamentoCartao lancamento, Cartao cartao) {
        LocalDate data = lancamento.getDataLancamento();
        int diaFechamento = cartao.getDiaFechamento();
        int diaVencimento = cartao.getDiaVencimento();

        YearMonth mesFatura;

        // Se a compra foi feita até o dia de fechamento ? entra na fatura do mês atual
        if (data.getDayOfMonth() <= diaFechamento) {
            mesFatura = YearMonth.from(data);
        } else {
            // Se foi feita após o fechamento ? entra na fatura do mês seguinte
            mesFatura = YearMonth.from(data.plusMonths(1));
        }

        return mesFatura;
    }

    // private YearMonth calcularMesFatura(LancamentoCartao lancamento, Cartao cartao) {
    //     LocalDate data = lancamento.getDataLancamento();
    //     int diaFechamento = cartao.getDiaFechamento();

    //     if (data.getDayOfMonth() > diaFechamento) {
    //         // Cai na fatura do próximo mês
    //         return YearMonth.from(data.plusMonths(1));
    //     } else {
    //         // Cai na fatura do mês corrente
    //         return YearMonth.from(data);
    //     }
    // }

}

