package uniesp.unibolos.internal.pagamento.entity;

import uniesp.unibolos.internal.encomenda.entity.EncomendaEntity;
import jakarta.persistence.*;
import lombok.*;
import uniesp.unibolos.shared.exception.RegraNegocioException;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;

@Entity
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@Table(name = "pagamentos")
public class PagamentoEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long idPagamento;


    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "id_encomenda", nullable = false)
    private EncomendaEntity encomenda;

    @Column(nullable = false, precision = 10, scale = 2)
    private BigDecimal valor;

    @Column(nullable = false)
    private LocalDateTime dataPagamento;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 30)
    private FormaPagamento formaPagamento;

    @Column(name = "estornado_em")
    private LocalDateTime estornadoEm;

    public PagamentoEntity(BigDecimal valor, FormaPagamento formaPagamento) {
        validarValor(valor);
        if (formaPagamento == null) {
            throw new RegraNegocioException("A forma de pagamento é obrigatória.");
        }
        this.valor = valor;
        this.formaPagamento = formaPagamento;
        this.dataPagamento = LocalDateTime.now().truncatedTo(ChronoUnit.MICROS);
    }

    public void corrigir(BigDecimal valor, FormaPagamento formaPagamento) {
        validarAtivo();
        validarValor(valor);
        if (formaPagamento == null) {
            throw new RegraNegocioException("A forma de pagamento é obrigatória.");
        }
        this.valor = valor;
        this.formaPagamento = formaPagamento;
    }

    public void estornar() {
        validarAtivo();
        this.estornadoEm = LocalDateTime.now().truncatedTo(ChronoUnit.MICROS);
    }

    public boolean isEstornado() {
        return estornadoEm != null;
    }

    public void validarAtivo() {
        if (isEstornado()) {
            throw new RegraNegocioException("Um pagamento estornado não pode ser alterado novamente.");
        }
    }

    private void validarValor(BigDecimal valor) {
        if (valor == null || valor.compareTo(BigDecimal.ZERO) <= 0) {
            throw new RegraNegocioException("O valor do pagamento deve ser maior que zero.");
        }
    }

    public void associarEncomenda(EncomendaEntity encomenda) { this.encomenda = encomenda; }

}
