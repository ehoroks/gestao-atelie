package br.com.atelie.api;

import org.junit.jupiter.api.Test;
import org.springframework.dao.OptimisticLockingFailureException;
import org.springframework.http.HttpStatus;
import org.springframework.web.multipart.MaxUploadSizeExceededException;
import org.springframework.web.multipart.support.MissingServletRequestPartException;

import static org.assertj.core.api.Assertions.assertThat;

class TratadorGlobalDeExcecoesTest {

    @Test
    void conflitoDeVersaoJpaRetorna409SemTrocarContratoDeErroDaApi() {
        var resposta = new TratadorGlobalDeExcecoes().tratarConcorrenciaOtimista(
                new OptimisticLockingFailureException("versao desatualizada"));

        assertThat(resposta.getStatusCode()).isEqualTo(HttpStatus.CONFLICT);
        assertThat(resposta.getBody()).isNotNull();
        assertThat(resposta.getBody().mensagem()).contains("alterado por outra operacao");
    }

    @Test
    void uploadSemArquivoRetorna400() {
        var resposta = new TratadorGlobalDeExcecoes().tratarArquivoAusente(
                new MissingServletRequestPartException("arquivo"));

        assertThat(resposta.getStatusCode()).isEqualTo(HttpStatus.BAD_REQUEST);
        assertThat(resposta.getBody().mensagem()).contains("arquivo");
    }

    @Test
    void uploadAcimaDoLimiteRetorna413() {
        var resposta = new TratadorGlobalDeExcecoes().tratarArquivoGrande(
                new MaxUploadSizeExceededException(3 * 1024 * 1024));

        assertThat(resposta.getStatusCode()).isEqualTo(HttpStatus.PAYLOAD_TOO_LARGE);
        assertThat(resposta.getBody().mensagem()).contains("2 MB");
    }
}
