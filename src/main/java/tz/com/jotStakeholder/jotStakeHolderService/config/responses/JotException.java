package tz.com.jotStakeholder.jotStakeHolderService.config.responses;


import lombok.Data;
import tz.com.jotStakeholder.jotStakeHolderService.config.enums.ResponseEnum;


@Data
public class JotException extends RuntimeException {
	
	private ResponseEnum respEnum;
	
	public JotException(String message, ResponseEnum respEnum) {
		super(message);
		this.respEnum=respEnum;
	}
	
	public JotException(String message) {
		super(message);
		this.respEnum=ResponseEnum.FAILED;
	}

	public JotException(ResponseEnum respEnum) {
		super(respEnum.getStatusMessage());
		this.respEnum = respEnum;
	}

}

