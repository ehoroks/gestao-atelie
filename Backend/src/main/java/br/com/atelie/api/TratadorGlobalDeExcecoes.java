package br.com.atelie.api;

import br.com.atelie.comum.DominioException;
import br.com.atelie.comum.EstoqueInsuficienteException;
import br.com.atelie.comum.RecursoJaExistenteException;
import br.com.atelie.comum.RecursoNaoEncontradoException;
import br.com.atelie.comum.RegraNegocioException;
import br.com.atelie.comum.TransicaoInvalidaException;
import br.com.atelie.usuario.CredenciaisInvalidasException;
import br.com.atelie.venda.VendaNaoEditavelException;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.dao.OptimisticLockingFailureException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.multipart.MaxUploadSizeExceededException;
import org.springframework.web.multipart.support.MissingServletRequestPartException;

import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Traducao da hierarquia DominioException para HTTP (base do D2).
 *
 * 400 - payload invalido; 401 - credenciais; 404 - nao encontrado;
 * 409 - conflito/estoque/transicao; 422 - invariante de dominio.
 */
@RestControllerAdvice
public class TratadorGlobalDeExcecoes {

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ErroResposta> tratarValidacao(MethodArgumentNotValidException ex) {
        Map<String, String> campos = new LinkedHashMap<>();
        ex.getBindingResult().getFieldErrors().forEach(erro ->
                campos.putIfAbsent(erro.getField(), erro.getDefaultMessage()));
        return resposta(HttpStatus.BAD_REQUEST, "Dados invalidos", campos);
    }

    /** Upload sem o arquivo "arquivo" ou com arquivo maior que o limite. */
    @ExceptionHandler(MissingServletRequestPartException.class)
    public ResponseEntity<ErroResposta> tratarArquivoAusente(MissingServletRequestPartException ex) {
        return resposta(HttpStatus.BAD_REQUEST, "envie a imagem no campo 'arquivo'");
    }

    @ExceptionHandler(MaxUploadSizeExceededException.class)
    public ResponseEntity<ErroResposta> tratarArquivoGrande(MaxUploadSizeExceededException ex) {
        return resposta(HttpStatus.PAYLOAD_TOO_LARGE, "a imagem deve ter no maximo 2 MB");
    }

    @ExceptionHandler(CredenciaisInvalidasException.class)
    public ResponseEntity<ErroResposta> tratarCredenciais(CredenciaisInvalidasException ex) {
        return resposta(HttpStatus.UNAUTHORIZED, ex.getMessage());
    }

    @ExceptionHandler(RecursoNaoEncontradoException.class)
    public ResponseEntity<ErroResposta> tratarNaoEncontrado(RecursoNaoEncontradoException ex) {
        return resposta(HttpStatus.NOT_FOUND, ex.getMessage());
    }

    @ExceptionHandler(RecursoJaExistenteException.class)
    public ResponseEntity<ErroResposta> tratarConflito(RecursoJaExistenteException ex) {
        return resposta(HttpStatus.CONFLICT, ex.getMessage());
    }

    @ExceptionHandler(DataIntegrityViolationException.class)
    public ResponseEntity<ErroResposta> tratarIntegridade(DataIntegrityViolationException ex) {
        return resposta(HttpStatus.CONFLICT, "Registro em conflito com dados ja existentes");
    }

    @ExceptionHandler(OptimisticLockingFailureException.class)
    public ResponseEntity<ErroResposta> tratarConcorrenciaOtimista(OptimisticLockingFailureException ex) {
        return resposta(HttpStatus.CONFLICT,
                "O registro foi alterado por outra operacao; recarregue e tente novamente");
    }

    @ExceptionHandler(EstoqueInsuficienteException.class)
    public ResponseEntity<ErroResposta> tratarEstoque(EstoqueInsuficienteException ex) {
        return resposta(HttpStatus.CONFLICT, ex.getMessage());
    }

    @ExceptionHandler(TransicaoInvalidaException.class)
    public ResponseEntity<ErroResposta> tratarTransicao(TransicaoInvalidaException ex) {
        return resposta(HttpStatus.CONFLICT, ex.getMessage());
    }

    @ExceptionHandler(VendaNaoEditavelException.class)
    public ResponseEntity<ErroResposta> tratarVendaNaoEditavel(VendaNaoEditavelException ex) {
        return resposta(HttpStatus.CONFLICT, ex.getMessage());
    }

    @ExceptionHandler(RegraNegocioException.class)
    public ResponseEntity<ErroResposta> tratarRegra(RegraNegocioException ex) {
        return resposta(HttpStatus.UNPROCESSABLE_CONTENT, ex.getMessage());
    }

    @ExceptionHandler(DominioException.class)
    public ResponseEntity<ErroResposta> tratarDominio(DominioException ex) {
        return resposta(HttpStatus.UNPROCESSABLE_CONTENT, ex.getMessage());
    }

    private static ResponseEntity<ErroResposta> resposta(HttpStatus status, String mensagem) {
        return ResponseEntity.status(status)
                .body(ErroResposta.de(status.value(), status.getReasonPhrase(), mensagem));
    }

    private static ResponseEntity<ErroResposta> resposta(HttpStatus status, String mensagem,
                                                         Map<String, String> campos) {
        return ResponseEntity.status(status)
                .body(ErroResposta.de(status.value(), status.getReasonPhrase(), mensagem, campos));
    }
}
