package AgendamentoHorarios;

public class CPF {
   private String cpf;

   public CPF(String cpf) {
       this.cpf = cpf;
       }
   public CPF(){
   }
   public String getCpf() {
        return cpf;
    }
    public void setCpf(String cpf) {

    }

    @Override
    public String toString() {
        return "CPF{" +
                "cpf='" + cpf + '\'' +
                '}';
    }
}
