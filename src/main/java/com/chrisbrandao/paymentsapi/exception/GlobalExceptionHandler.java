package com.chrisbrandao.paymentsapi.exception;

import org.springframework.http.HttpStatus;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;

import java.time.LocalDateTime;
import java.util.List;

@RestControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(RecursoNaoEncontradoException.class)
    @ResponseStatus(HttpStatus.NOT_FOUND)
    public RespostaErro naoEncontrado(RecursoNaoEncontradoException e) {
        return RespostaErro.de(404, "Não encontrado", e.getMessage());
    }

    @ExceptionHandler(TransicaoStatusInvalidaException.class)
    @ResponseStatus(HttpStatus.CONFLICT)
    public RespostaErro transicaoInvalida(TransicaoStatusInvalidaException e) {
        return RespostaErro.de(409, "Conflito", e.getMessage());
    }

    @ExceptionHandler(EstoqueInsuficienteException.class)
    @ResponseStatus(HttpStatus.UNPROCESSABLE_CONTENT)
    public RespostaErro estoqueInsuficiente(EstoqueInsuficienteException e) {
        return RespostaErro.de(422, "Estoque insuficiente", e.getMessage());
    }

    @ExceptionHandler(GatewayPagamentoException.class)
    @ResponseStatus(HttpStatus.BAD_GATEWAY)
    public RespostaErro gateway(GatewayPagamentoException e) {
        return RespostaErro.de(502, "Erro no gateway de pagamento", e.getMessage());
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    public RespostaErro validacao(MethodArgumentNotValidException e) {
        List<String> detalhes = e.getBindingResult().getFieldErrors().stream()
                .map(erro -> erro.getField() + ": " + erro.getDefaultMessage())
                .toList();
        return new RespostaErro(400, "Dados inválidos", "Verifique os campos enviados", detalhes, LocalDateTime.now());
    }

    @ExceptionHandler(MethodArgumentTypeMismatchException.class)
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    public RespostaErro parametroInvalido(MethodArgumentTypeMismatchException e) {
        return RespostaErro.de(400, "Parâmetro inválido", "Valor inválido para '" + e.getName() + "': " + e.getValue());
    }

    @ExceptionHandler(HttpMessageNotReadableException.class)
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    public RespostaErro jsonInvalido(HttpMessageNotReadableException e) {
        return RespostaErro.de(400, "JSON inválido", "O corpo da requisição está mal formatado");
    }

    @ExceptionHandler(Exception.class)
    @ResponseStatus(HttpStatus.INTERNAL_SERVER_ERROR)
    public RespostaErro erroInesperado(Exception e) {
        return RespostaErro.de(500, "Erro interno", "Ocorreu um erro inesperado");
    }
}