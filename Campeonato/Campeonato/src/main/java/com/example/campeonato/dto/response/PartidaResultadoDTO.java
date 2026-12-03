
package com.example.campeonato.dto.response;

public class PartidaResultadoDTO {

    private Integer idPartida;
    private Integer rodada;

    private String timeMandante;
    private String timeVisitante;

    private Integer golsMandante;
    private Integer golsVisitante;

    private String status;

    public PartidaResultadoDTO(
            Integer idPartida,
            Integer rodada,
            String timeMandante,
            String timeVisitante,
            Integer golsMandante,
            Integer golsVisitante,
            String status) {

        this.idPartida = idPartida;
        this.rodada = rodada;
        this.timeMandante = timeMandante;
        this.timeVisitante = timeVisitante;
        this.golsMandante = golsMandante;
        this.golsVisitante = golsVisitante;
        this.status = status;
    }

    // Os Getters
    public Integer getIdPartida() {
        return idPartida;
    }

    public Integer getRodada() {
        return rodada;
    }

    public String getTimeMandante() {
        return timeMandante;
    }

    public String getTimeVisitante() {
        return timeVisitante;
    }

    public Integer getGolsMandante() {
        return golsMandante;
    }

    public Integer getGolsVisitante() {
        return golsVisitante;
    }

    public String getStatus() {
        return status;
    }
}

