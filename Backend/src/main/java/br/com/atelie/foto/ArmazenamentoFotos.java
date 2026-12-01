package br.com.atelie.foto;

import br.com.atelie.comum.RecursoNaoEncontradoException;
import br.com.atelie.comum.RegraNegocioException;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.Map;
import java.util.UUID;
import java.util.regex.Pattern;

/**
 * Guarda as fotos em disco, fora do banco, e devolve uma URL curta para o
 * campo Produto.foto. O diretorio e configuravel por FOTOS_DIR.
 */
@Service
public class ArmazenamentoFotos {
    private static final long TAMANHO_MAXIMO = 2L * 1024 * 1024;
    private static final Map<String, String> EXTENSOES = Map.of(
            "image/jpeg", "jpg",
            "image/png", "png",
            "image/webp", "webp",
            "image/gif", "gif",
            "image/jpg", "jpg");
    private static final Pattern NOME_VALIDO = Pattern.compile(
            "[0-9a-f]{8}-[0-9a-f]{4}-[0-9a-f]{4}-[0-9a-f]{4}-[0-9a-f]{12}\\.(jpg|png|webp|gif)");

    private final Path diretorio;

    public ArmazenamentoFotos(@Value("${app.fotos.diretorio}") String diretorio) throws IOException {
        this.diretorio = Path.of(diretorio).toAbsolutePath().normalize();
        Files.createDirectories(this.diretorio);
    }

    public FotoResponse salvar(MultipartFile arquivo) {
        if (arquivo == null || arquivo.isEmpty()) {
            throw new RegraNegocioException("escolha uma imagem para enviar");
        }
        if (arquivo.getSize() > TAMANHO_MAXIMO) {
            throw new RegraNegocioException("a imagem deve ter no maximo 2 MB");
        }

        String tipo = arquivo.getContentType() == null ? "" : arquivo.getContentType().toLowerCase();
        String extensao = EXTENSOES.get(tipo);
        if (extensao == null) {
            throw new RegraNegocioException("formato nao aceito: use JPG, PNG, WEBP ou GIF");
        }

        String nome = UUID.randomUUID() + "." + extensao;
        try {
            Files.copy(arquivo.getInputStream(), caminho(nome), StandardCopyOption.REPLACE_EXISTING);
        } catch (IOException erro) {
            throw new IllegalStateException("nao foi possivel salvar a imagem", erro);
        }
        return new FotoResponse(nome, "/api/fotos/" + nome, tipo, arquivo.getSize());
    }

    public FotoResponse buscar(String nome) {
        validarNome(nome);
        Path arquivo = caminho(nome);
        if (!Files.isRegularFile(arquivo)) {
            throw new RecursoNaoEncontradoException("Foto", nome);
        }
        String extensao = nome.substring(nome.lastIndexOf('.') + 1);
        String tipo = extensao.equals("jpg") ? "image/jpeg" : "image/" + extensao;
        try {
            return new FotoResponse(nome, "/api/fotos/" + nome, tipo, Files.size(arquivo));
        } catch (IOException erro) {
            throw new IllegalStateException("nao foi possivel ler a imagem", erro);
        }
    }

    public byte[] ler(String nome) {
        validarNome(nome);
        try {
            return Files.readAllBytes(caminho(nome));
        } catch (IOException erro) {
            throw new IllegalStateException("nao foi possivel ler a imagem", erro);
        }
    }

    private Path caminho(String nome) {
        validarNome(nome);
        return diretorio.resolve(nome);
    }

    private static void validarNome(String nome) {
        if (nome == null || !NOME_VALIDO.matcher(nome).matches()) {
            throw new RegraNegocioException("nome de imagem invalido");
        }
    }
}
