package pe.edu.upc.latia_lati.dtos;

public class CountTreatmentsByRouteDTO {
    private String administrationRoute;
    private int total;

    public String getAdministrationRoute() {
        return administrationRoute;
    }

    public void setAdministrationRoute(String administrationRoute) {
        this.administrationRoute = administrationRoute;
    }

    public int getTotal() {
        return total;
    }

    public void setTotal(int total) {
        this.total = total;
    }
}
