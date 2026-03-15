package anthos.samples.bankofanthos.goalsservice.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import java.util.Date;

public class TransactionDTO {
    @JsonProperty("fromAccountNum")
    private String fromAccountNum;
    @JsonProperty("fromRoutingNum")
    private String fromRoutingNum;
    @JsonProperty("toAccountNum")
    private String toAccountNum;
    @JsonProperty("toRoutingNum")
    private String toRoutingNum;
    @JsonProperty("amount")
    private Integer amount;
    @JsonProperty("timestamp")
    private Date timestamp;

    public String getFromAccountNum() { return fromAccountNum; }
    public void setFromAccountNum(String fromAccountNum) { this.fromAccountNum = fromAccountNum; }

    public String getFromRoutingNum() { return fromRoutingNum; }
    public void setFromRoutingNum(String fromRoutingNum) { this.fromRoutingNum = fromRoutingNum; }

    public String getToAccountNum() { return toAccountNum; }
    public void setToAccountNum(String toAccountNum) { this.toAccountNum = toAccountNum; }

    public String getToRoutingNum() { return toRoutingNum; }
    public void setToRoutingNum(String toRoutingNum) { this.toRoutingNum = toRoutingNum; }

    public Integer getAmount() { return amount; }
    public void setAmount(Integer amount) { this.amount = amount; }

    public Date getTimestamp() { return timestamp; }
    public void setTimestamp(Date timestamp) { this.timestamp = timestamp; }
}
