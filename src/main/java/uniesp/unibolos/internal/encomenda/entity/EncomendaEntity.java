
package uniesp.unibolos.internal.encomenda.entity;

import uniesp.unibolos.internal.cliente.entity.ClienteEntity;
import uniesp.unibolos.internal.funcionario.entity.FuncionarioEntity;
import uniesp.unibolos.internal.historico.entity.HistoricoEntity;
import uniesp.unibolos.internal.pagamento.entity.PagamentoEntity;
import jakarta.persistence.*;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Entity
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@Table(name = "encomendas")
public class EncomendaEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id_encomenda;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "id_cliente", nullable = false)
    private ClienteEntity cliente;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "id_funcionario", nullable = false)
    private FuncionarioEntity funcionario;

    @OneToMany(mappedBy = "encomenda")
    private List<PagamentoEntity> pagamentos = new ArrayList<>();

    @OneToMany(mappedBy = "encomenda")
    private List<HistoricoEntity> historicos = new ArrayList<>();

    @Column(nullable = false, columnDefinition = "TEXT")
    private String descricao;

    @Column(nullable = false)
    private int quantidade;

    @Column(nullable = false, precision = 10, scale = 2)
    private BigDecimal valorTotal;

    @Column(nullable = false)
    private LocalDateTime dataPedido;

    @Column(nullable = false)
    private LocalDate dataEntrega;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 30)
    private StatusEncomenda status;

    @Column(columnDefinition = "TEXT")
    private String observacoes;

    public EncomendaEntity(String descricao, int quantidade, BigDecimal valorTotal,
                           LocalDate dataEntrega, StatusEncomenda status, String observacoes) {
        this.descricao = descricao;
        this.quantidade = quantidade;
        this.valorTotal = valorTotal;
        this.dataEntrega = dataEntrega;
        this.status = status;
        this.observacoes = observacoes;
        this.dataPedido = LocalDateTime.now();
    }


    public void associarCliente(ClienteEntity cliente) {
        this.cliente = cliente;
    }

    public void associarFuncionario(FuncionarioEntity funcionario) {
        this.funcionario = funcionario;
    }

    public void associarPagamento(PagamentoEntity pagamento) {
        pagamentos.add(pagamento);
        pagamento.associarEncomenda(this);
    }

    public void associarHistorico(HistoricoEntity historico) {
        historicos.add(historico);
        historico.associarEncomenda(this);
    }

    public void alterarDados(String descricao, int quantidade, BigDecimal valorTotal,
                             LocalDate dataEntrega, String observacoes) {
        this.descricao = descricao;
        this.quantidade = quantidade;
        this.valorTotal = valorTotal;
        this.dataEntrega = dataEntrega;
        this.observacoes = observacoes;
    }

    public void alterarStatus(StatusEncomenda status) {
        this.status = status;
    }

    public void cancelar() {
        this.status = StatusEncomenda.CANCELADA;
    }
}
