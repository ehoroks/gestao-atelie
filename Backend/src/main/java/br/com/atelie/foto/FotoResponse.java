package br.com.atelie.foto;

/** DTO publico do upload: a URL ja pode ser gravada no campo foto do produto. */
public record FotoResponse(
        String nome,
        String url,
        String contentType,
        long tamanho
) { }
