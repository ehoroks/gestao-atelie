package br.com.atelie.foto;

import org.springframework.http.CacheControl;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.time.Duration;

/** Upload de imagem para o cadastro de pecas (RF02). */
@RestController
@RequestMapping("/api/fotos")
public class FotoController {
    private final ArmazenamentoFotos armazenamento;

    public FotoController(ArmazenamentoFotos armazenamento) { this.armazenamento = armazenamento; }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public FotoResponse enviar(@RequestParam("arquivo") MultipartFile arquivo) {
        return armazenamento.salvar(arquivo);
    }

    /**
     * Publico: tags <img> nao enviam o cabecalho Authorization. O nome e um
     * UUID, entao a URL nao permite listar as fotos do atelie.
     */
    @GetMapping("/{nome}")
    public ResponseEntity<byte[]> buscar(@PathVariable String nome) {
        FotoResponse foto = armazenamento.buscar(nome);
        return ResponseEntity.ok()
                .contentType(MediaType.parseMediaType(foto.contentType()))
                .cacheControl(CacheControl.maxAge(Duration.ofDays(30)).cachePublic())
                .body(armazenamento.ler(nome));
    }
}
