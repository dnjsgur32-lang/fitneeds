package com.project.app.program.dto;

import com.project.app.admin.dto.TeacherInfoResponseDto;
import com.project.app.program.entity.Program;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ProgramResponseDto {

	private Long progId;
	private String progNm;
	private Integer oneTimeAmt;
<<<<<<< HEAD
=======
	private Integer rwdGamePnt;
>>>>>>> parent of da1f75c (aws db 에 맞게 프로그램 수정 함. 개인 패키지 확인 필요. 및 수정.)
	private boolean useYn;
	private Long sportId;
	private String sportNm;
	private String sportMemo;
	
	private TeacherInfoResponseDto teacherInfo;
	
	public static ProgramResponseDto from(Program program, TeacherInfoResponseDto teacherInfo) {
		return ProgramResponseDto.builder()
				.progId(program.getProgId())
				.progNm(program.getProgNm())
				.oneTimeAmt(program.getOneTimeAmt())
<<<<<<< HEAD
=======
				.rwdGamePnt(program.getRwdGamePnt())
>>>>>>> parent of da1f75c (aws db 에 맞게 프로그램 수정 함. 개인 패키지 확인 필요. 및 수정.)
				.useYn(program.isUseYn())
				.sportId(program.getSportType().getSportId())
				.sportNm(program.getSportType().getSportNm())
				.sportMemo(program.getSportType().getSportMemo())
				.teacherInfo(teacherInfo)
				.build();
	}

}
