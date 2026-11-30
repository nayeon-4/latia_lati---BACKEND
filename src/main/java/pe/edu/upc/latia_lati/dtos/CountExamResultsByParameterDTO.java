package pe.edu.upc.latia_lati.dtos;

public class CountExamResultsByParameterDTO {
    private String parameterName;
    private int total;

    public String getParameterName() {
        return parameterName;
    }

    public void setParameterName(String parameterName) {
        this.parameterName = parameterName;
    }

    public int getTotal() {
        return total;
    }

    public void setTotal(int total) {
        this.total = total;
    }
}
