package br.com.livros.mapper;

import br.com.livros.dto.ReportDTO;
import br.com.livros.model.VwReport;
import org.mapstruct.Mapper;

@Mapper(componentModel = "spring")
public interface VwReportMapper {
    ReportDTO toDto(VwReport vwReport);
    VwReport toEntity(ReportDTO reportDTO);
}
