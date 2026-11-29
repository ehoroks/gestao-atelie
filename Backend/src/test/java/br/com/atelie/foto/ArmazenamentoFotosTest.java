package br.com.atelie.foto;

import br.com.atelie.comum.RegraNegocioException;
import br.com.atelie.comum.RecursoNaoEncontradoException;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.springframework.mock.web.MockMultipartFile;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.regex.Pattern;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class ArmazenamentoFotosTest {

    @TempDir Path diretorio;

    private static final Pattern NOME_UUID = Pattern.compile(
            "[0-9a-f]{8}-[0-9a-f]{4}-[0-9a-f]{4}-[0-9a-f]{4}-[0-9a-f]{12}\\.png");

    @Test
    void salvaComNomeUuidEDevolveUrlParaOCampoFoto() throws Exception {
        var armazenamento = new ArmazenamentoFotos(diretorio.toString());
        byte[] conteudo = "imagem".getBytes();

        FotoResponse foto = armazenamento.salvar(
                new MockMultipartFile("arquivo", "vestido.png", "image/png", conteudo));

        assertThat(NOME_UUID.matcher(foto.nome()).matches()).isTrue();
        assertThat(foto.url()).isEqualTo("/api/fotos/" + foto.nome());
        assertThat(foto.contentType()).isEqualTo("image/png");
        assertThat(Files.readAllBytes(diretorio.resolve(foto.nome()))).isEqualTo(conteudo);
        assertThat(armazenamento.ler(foto.nome())).isEqualTo(conteudo);
        assertThat(armazenamento.buscar(foto.nome()).tamanho()).isEqualTo(conteudo.length);
    }

    @Test
    void rejeitaFormatoNaoImagem() throws Exception {
        var armazenamento = new ArmazenamentoFotos(diretorio.toString());
        var arquivo = new MockMultipartFile("arquivo", "lista.pdf", "application/pdf", new byte[] {1});

        assertThatThrownBy(() -> armazenamento.salvar(arquivo))
                .isInstanceOf(RegraNegocioException.class)
                .hasMessageContaining("formato nao aceito");
    }

    @Test
    void rejeitaArquivoMaiorQueDoisMb() throws Exception {
        var armazenamento = new ArmazenamentoFotos(diretorio.toString());
        var arquivo = new MockMultipartFile("arquivo", "grande.png", "image/png", new byte[2 * 1024 * 1024 + 1]);

        assertThatThrownBy(() -> armazenamento.salvar(arquivo))
                .isInstanceOf(RegraNegocioException.class)
                .hasMessageContaining("2 MB");
    }

    @Test
    void naoPermiteTraversalDeDiretorio() throws Exception {
        var armazenamento = new ArmazenamentoFotos(diretorio.toString());

        assertThatThrownBy(() -> armazenamento.ler("../application.yml"))
                .isInstanceOf(RegraNegocioException.class)
                .hasMessageContaining("invalido");
        assertThatThrownBy(() -> armazenamento.buscar("inexistente.png"))
                .isInstanceOf(RegraNegocioException.class);
    }

    @Test
    void fotoInexistenteRetorna404() throws Exception {
        var armazenamento = new ArmazenamentoFotos(diretorio.toString());
        String nome = "123e4567-e89b-12d3-a456-426614174000.png";

        assertThatThrownBy(() -> armazenamento.buscar(nome))
                .isInstanceOf(RecursoNaoEncontradoException.class);
    }
}
