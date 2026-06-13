package com.jbsystem.core.service.core.impl;

import com.jbsystem.web.controller.CategoriaController;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;

import com.jbsystem.core.model.conta.Cartao;
import com.jbsystem.core.model.conta.Conta;
import com.jbsystem.core.model.conta.ContaCorrente;
import com.jbsystem.core.model.enumeration.TipoCategoria;
import com.jbsystem.core.model.lancamento.Lancamento;
import com.jbsystem.core.model.lancamento.LancamentoCartao;
import com.jbsystem.core.model.lancamento.LancamentoContaCorrente;
import com.jbsystem.core.model.lancamento.LancamentoInvestimento;
import com.jbsystem.core.repository.LancamentoRepository;
import com.jbsystem.core.service.core.ContaService;
import com.jbsystem.core.service.core.LancamentoService;

import jakarta.persistence.EntityNotFoundException;
import jakarta.transaction.Transactional;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@Service
public class LancamentoServiceImpl implements LancamentoService {

    private final ContaService contaService;
    private final LancamentoRepository repository;

    public LancamentoServiceImpl(LancamentoRepository repository, ContaService contaService) {
        this.repository = repository;
        this.contaService = contaService;
    }

    @Override
    @Transactional
    // Salvar qualquer subtipo de Lancamento
    public Lancamento salvar(Lancamento lancamento) {
        // Atualizar o saldo da Conta antes de salvar o lançamento
        Conta conta = lancamento.getConta();
        if (conta != null) {
            // Se for despesa, subtrai; se for receita, soma
            if (lancamento.getCategoria().getTipoCategoria() == TipoCategoria.DESPESA) {
                conta.setSaldo(conta.getSaldo().subtract(lancamento.getValor()));
            } else if (lancamento.getCategoria().getTipoCategoria() == TipoCategoria.RECEITA) {
                conta.setSaldo(conta.getSaldo().add(lancamento.getValor()));
            }
            //contaService.salvar(conta); // persistir a atualização
            contaService.atualizar(conta.getId(), conta);
        }
        // Agora sim, salva o lançamento
        return repository.save(lancamento);
    }

    @Override
    // Buscar todos os lançamentos paginados
    public Page<Lancamento> getAll(Pageable pageable) {
        return repository.findAll(pageable);
    }

    @Override
    // Buscar por ID
    public Optional<Lancamento> getById(Integer id) {
        return repository.findById(id);
    }

    @Override
    @Transactional
    public void deletar(Integer id) {
        Lancamento lancamento = repository.findById(id)
            .orElseThrow(() -> new EntityNotFoundException("Lançamento não encontrado"));
        Conta conta = lancamento.getConta();

        // --- Conta Corrente ---
        if (conta instanceof ContaCorrente && conta != null) {
            if (lancamento.getCategoria().getTipoCategoria() == TipoCategoria.DESPESA 
                && !lancamento.getCategoria().getNome().equals("Pagamento de Fatura")) {
                conta.setSaldo(conta.getSaldo().add(lancamento.getValor()));
            } else if (lancamento.getCategoria().getTipoCategoria() == TipoCategoria.RECEITA) {
                conta.setSaldo(conta.getSaldo().subtract(lancamento.getValor()));
            }
            contaService.atualizar(conta.getId(), conta);
        }

        // --- Cartão ---
        if (conta instanceof Cartao && conta != null) {
            Cartao cc = (Cartao) conta;

            // Só estorna no cartão se NÃO estiver pago
            if (! (lancamento instanceof LancamentoCartao && ((LancamentoCartao) lancamento).getPago())) {
                if (lancamento.getCategoria().getTipoCategoria() == TipoCategoria.DESPESA) {
                    conta.setSaldo(conta.getSaldo().add(lancamento.getValor()));
                } else if (lancamento.getCategoria().getTipoCategoria() == TipoCategoria.RECEITA) {
                    conta.setSaldo(conta.getSaldo().subtract(lancamento.getValor()));
                }
                contaService.atualizar(conta.getId(), conta);
            }

            // Estorno para Conta Pagadora continua igual
            if (lancamento instanceof LancamentoCartao) {
                LancamentoCartao lc = (LancamentoCartao) lancamento;
                if (Boolean.TRUE.equals(lc.getPago()) && lc.getContaPagadoraId() != null) {
                    ContaCorrente contaPagadora = (ContaCorrente) contaService.buscarPorId(lc.getContaPagadoraId())
                        .orElseThrow(() -> new EntityNotFoundException("Conta pagadora não encontrada"));

                    if (lc.getCategoria().getTipoCategoria() == TipoCategoria.DESPESA) {
                        contaPagadora.setSaldo(contaPagadora.getSaldo().add(lc.getValor()));
                    } else if (lc.getCategoria().getTipoCategoria() == TipoCategoria.RECEITA) {
                        contaPagadora.setSaldo(contaPagadora.getSaldo().subtract(lc.getValor()));
                    }
                    contaService.atualizar(contaPagadora.getId(), contaPagadora);
                }
            }
        }


        repository.deleteById(id);
    }

    @Override
    public List<Lancamento> filtrar(LocalDate dataInicio, LocalDate dataFim, String texto) {
        Specification<Lancamento> spec = Specification.where(null);

        if (dataInicio != null) {
            spec = spec.and((root, query, cb) -> cb.greaterThanOrEqualTo(root.get("dataLancamento"), dataInicio));
        }
        if (dataFim != null) {
            spec = spec.and((root, query, cb) -> cb.lessThanOrEqualTo(root.get("dataLancamento"), dataFim));
        }
        if (texto != null && !texto.trim().isEmpty()) {
            String filtro = "%" + texto.toLowerCase() + "%";
            spec = spec.and((root, query, cb) -> cb.or(
                cb.like(cb.lower(root.get("descricao")), filtro),
                cb.like(cb.lower(root.get("observacao")), filtro),
                cb.like(cb.lower(root.join("categoria").get("nome")), filtro),
                cb.like(cb.lower(root.join("conta").get("nome")), filtro)
            ));
        }

        return repository.findAll(spec);
    }

    @Override
    @Transactional
    public Lancamento atualizar(Integer id, Lancamento novoLancamento) {
        // Buscar o lançamento original
        Lancamento lancamentoAntigo = repository.findById(id)
            .orElseThrow(() -> new EntityNotFoundException("Lançamento não encontrado"));

        Conta conta = lancamentoAntigo.getConta();
        boolean valorMudou = lancamentoAntigo.getValor().compareTo(novoLancamento.getValor()) != 0;
        boolean categoriaMudou = !lancamentoAntigo.getCategoria().equals(novoLancamento.getCategoria());

        // Só recalcular saldo se valor ou categoria mudaram
        // Ajuste de saldo se necessário
        if (conta != null && (valorMudou || categoriaMudou)) {
            ajustarSaldo(conta, lancamentoAntigo, true);   // estorna antigo
            ajustarSaldo(conta, novoLancamento, false);    // aplica novo
            contaService.atualizar(conta.getId(), conta);
        }

        // Atualizar campos comuns
        lancamentoAntigo.setDescricao(novoLancamento.getDescricao());
        lancamentoAntigo.setValor(novoLancamento.getValor());
        lancamentoAntigo.setDataLancamento(novoLancamento.getDataLancamento());
        lancamentoAntigo.setObservacao(novoLancamento.getObservacao());
        lancamentoAntigo.setCategoria(novoLancamento.getCategoria());
        lancamentoAntigo.setConta(novoLancamento.getConta());

        // Atualizar campos específicos de cada subtipo
        if (lancamentoAntigo instanceof LancamentoContaCorrente 
                && novoLancamento instanceof LancamentoContaCorrente) {
            ((LancamentoContaCorrente) lancamentoAntigo)
                .setPago(((LancamentoContaCorrente) novoLancamento).getPago());
        } else if (lancamentoAntigo instanceof LancamentoInvestimento 
                && novoLancamento instanceof LancamentoInvestimento) {
            ((LancamentoInvestimento) lancamentoAntigo)
                .setTipoInvestimento(((LancamentoInvestimento) novoLancamento).getTipoInvestimento());
        } else if (lancamentoAntigo instanceof LancamentoCartao 
            && novoLancamento instanceof LancamentoCartao) {
            ((LancamentoCartao) lancamentoAntigo).setQuantidadeParcela(((LancamentoCartao) novoLancamento).getQuantidadeParcela());
            ((LancamentoCartao) lancamentoAntigo).setParcelaAtual(((LancamentoCartao) novoLancamento).getParcelaAtual());
            ((LancamentoCartao) lancamentoAntigo).setPago(((LancamentoCartao) novoLancamento).getPago());
            ((LancamentoCartao) lancamentoAntigo).setContaPagadoraId(((LancamentoCartao) novoLancamento).getContaPagadoraId());
        }

        // log.info("lancamentoAntigo={}", lancamentoAntigo);
        // log.info("novoLancamento={}", novoLancamento);
        // log.info("lancamentoAntigo={}", lancamentoAntigo);

        return repository.save(lancamentoAntigo); // persistir a atualização 
    }

    private void ajustarSaldo(Conta conta, Lancamento lancamento, boolean estornar) {
        if (conta == null || lancamento == null) return;

        if (lancamento.getCategoria().getTipoCategoria() == TipoCategoria.DESPESA) {
            if (estornar) {
                conta.setSaldo(conta.getSaldo().add(lancamento.getValor()));
            } else {
                conta.setSaldo(conta.getSaldo().subtract(lancamento.getValor()));
            }
        } else if (lancamento.getCategoria().getTipoCategoria() == TipoCategoria.RECEITA) {
            if (estornar) {
                conta.setSaldo(conta.getSaldo().subtract(lancamento.getValor()));
            } else {
                conta.setSaldo(conta.getSaldo().add(lancamento.getValor()));
            }
        }
    }


}
