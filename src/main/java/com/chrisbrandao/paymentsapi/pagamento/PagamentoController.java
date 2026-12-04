package com.chrisbrandao.paymentsapi.pagamento;

import com.chrisbrandao.paymentsapi.exception.RespostaErro;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@RestController
@RequestMapping("/pagamentos")
@Tag(name = "Pagamentos")
public class PagamentoController {

    private final PagamentoService pagamentoService;

    public PagamentoController(PagamentoService pagamentoService) {
        this.pagamentoService = pagamentoService;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @Operation(summary = "Cria um pagamento Pix", description = "O valor é calculado pelo preço do celular x quantidade.")
    @ApiResponses({
            @ApiResponse(responseCode = "201", description = "Criado"),
            @ApiResponse(responseCode = "400", description = "Dados inválidos", content = @Content(schema = @Schema(implementation = RespostaErro.class))),
            @ApiResponse(responseCode = "404", description = "Celular não encontrado", content = @Content(schema = @Schema(implementation = RespostaErro.class))),
            @ApiResponse(responseCode = "422", description = "Sem estoque", content = @Content(schema = @Schema(implementation = RespostaErro.class)))
    })
    public PagamentoResponse criar(@RequestBody @Valid CriarPagamentoRequest request) {
        return pagamentoService.criar(request);
    }

    @GetMapping("/{id}")
    @Operation(summary = "Busca um pagamento pelo id")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "OK"),
            @ApiResponse(responseCode = "400", description = "Id inválido", content = @Content(schema = @Schema(implementation = RespostaErro.class))),
            @ApiResponse(responseCode = "404", description = "Pagamento não encontrado", content = @Content(schema = @Schema(implementation = RespostaErro.class)))
    })
    public PagamentoResponse buscarPorId(@PathVariable UUID id) {
        return pagamentoService.buscarPorId(id);
    }

    @PostMapping("/{id}/aprovar")
    @Operation(summary = "Aprova o pagamento no sandbox", description = "Muda para PAGO e baixa o estoque.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "OK"),
            @ApiResponse(responseCode = "404", description = "Pagamento não encontrado", content = @Content(schema = @Schema(implementation = RespostaErro.class))),
            @ApiResponse(responseCode = "409", description = "Pagamento não está pendente", content = @Content(schema = @Schema(implementation = RespostaErro.class))),
            @ApiResponse(responseCode = "502", description = "Erro no gateway", content = @Content(schema = @Schema(implementation = RespostaErro.class)))
    })
    public PagamentoResponse aprovar(@PathVariable UUID id) {
        return pagamentoService.aprovar(id);
    }

    @PostMapping("/{id}/recusar")
    @Operation(summary = "Recusa o pagamento no sandbox", description = "Muda para FALHOU.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "OK"),
            @ApiResponse(responseCode = "404", description = "Pagamento não encontrado", content = @Content(schema = @Schema(implementation = RespostaErro.class))),
            @ApiResponse(responseCode = "409", description = "Pagamento não está pendente", content = @Content(schema = @Schema(implementation = RespostaErro.class))),
            @ApiResponse(responseCode = "502", description = "Erro no gateway", content = @Content(schema = @Schema(implementation = RespostaErro.class)))
    })
    public PagamentoResponse recusar(@PathVariable UUID id) {
        return pagamentoService.recusar(id);
    }

    @PostMapping("/{id}/expirar")
    @Operation(summary = "Expira o pagamento no sandbox", description = "Muda para EXPIRADO.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "OK"),
            @ApiResponse(responseCode = "404", description = "Pagamento não encontrado", content = @Content(schema = @Schema(implementation = RespostaErro.class))),
            @ApiResponse(responseCode = "409", description = "Pagamento não está pendente", content = @Content(schema = @Schema(implementation = RespostaErro.class))),
            @ApiResponse(responseCode = "502", description = "Erro no gateway", content = @Content(schema = @Schema(implementation = RespostaErro.class)))
    })
    public PagamentoResponse expirar(@PathVariable UUID id) {
        return pagamentoService.expirar(id);
    }
}
