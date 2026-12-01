package uniesp.unibolos.internal.historico.entity;

import jakarta.persistence.*;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;
import uniesp.unibolos.internal.encomenda.entity.EncomendaEntity;
import uniesp.unibolos.internal.funcionario.entity.FuncionarioEntity;
import java.time.LocalDateTime;
import java.util.Objects;

@Entity
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@Table(name = "historicos")
public class HistoricoEntity {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_historico")
    private Long id_historico;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "id_encomenda", nullable = false)
    private EncomendaEntity encomenda;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "id_funcionario", nullable = false)
    private FuncionarioEntity funcionario;

    @Enumerated(EnumType.STRING)
    @Column(name = "tipo_operacao", nullable = false, length = 30)
    private TipoOperacaoHistorico tipoOperacao;

    @Column(name = "status_anterior", length = 30)
    private String statusAnterior;

    @Column(name = "status_novo", nullable = false, length = 30)
    private String statusNovo;

    @Column(name = "registrado_em", nullable = false)
    private LocalDateTime dataRegistro;

    @Column(name = "observacao", columnDefinition = "TEXT")
    private String observacao;

    public HistoricoEntity(TipoOperacaoHistorico tipoOperacao, String statusAnterior,
                           String statusNovo, String observacao) {
        this.tipoOperacao = Objects.requireNonNull(tipoOperacao);
        this.statusAnterior = statusAnterior;
        this.statusNovo = statusNovo;
        this.observacao = observacao;
        this.dataRegistro = LocalDateTime.now();
    }

    public void associarEncomenda(EncomendaEntity encomenda) {
        this.encomenda = Objects.requireNonNull(encomenda);
    }

    public void associarFuncionario(FuncionarioEntity funcionario) {
        this.funcionario = Objects.requireNonNull(funcionario);
    }
}
