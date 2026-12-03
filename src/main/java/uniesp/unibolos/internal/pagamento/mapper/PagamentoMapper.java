package uniesp.unibolos.internal.pagamento.mapper;

import uniesp.unibolos.internal.pagamento.dto.PagamentoResponse;
import uniesp.unibolos.internal.pagamento.dto.RegistrarPagamentoRequest;
import uniesp.unibolos.internal.pagamento.entity.PagamentoEntity;

public final class PagamentoMapper {

    private PagamentoMapper() {
    }

    public static PagamentoEntity paraEntidade(RegistrarPagamentoRequest request) {
        return new PagamentoEntity(request.valor(), request.formaPagamento());
    }

    public static PagamentoResponse paraResposta(PagamentoEntity pagamento) {
        return new PagamentoResponse(
                pagamento.getIdPagamento(),
                pagamento.getEncomenda().getId_encomenda(),
                pagamento.getValor(),
                pagamento.getDataPagamento(),
                pagamento.getFormaPagamento(),
                pagamento.isEstornado(),
                pagamento.getEstornadoEm()
        );
    }
}
