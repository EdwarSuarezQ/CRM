package com.crm;

import static org.assertj.core.api.Assertions.assertThat;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import com.crm.controller.ClienteController;
import com.crm.controller.DashboardController;
import com.crm.controller.OportunidadController;
import com.crm.controller.ProspectoController;
import com.crm.controller.TareaController;
import com.crm.service.ClienteService;
import com.crm.service.OportunidadService;
import com.crm.service.ProspectoService;
import com.crm.service.TareaService;
import com.crm.service.VendedorService;

@SpringBootTest
class CrmApplicationTests {

  @Autowired
  private ClienteController clienteController;

  @Autowired
  private DashboardController dashboardController;

  @Autowired
  private OportunidadController oportunidadController;

  @Autowired
  private ProspectoController prospectoController;

  @Autowired
  private TareaController tareaController;

  @Autowired
  private ClienteService clienteService;

  @Autowired
  private OportunidadService oportunidadService;

  @Autowired
  private ProspectoService prospectoService;

  @Autowired
  private TareaService tareaService;

  @Autowired
  private VendedorService vendedorService;

  @Test
  void contextLoads() {
    assertThat(clienteController).isNotNull();
    assertThat(dashboardController).isNotNull();
    assertThat(oportunidadController).isNotNull();
    assertThat(prospectoController).isNotNull();
    assertThat(tareaController).isNotNull();
    assertThat(clienteService).isNotNull();
    assertThat(oportunidadService).isNotNull();
    assertThat(prospectoService).isNotNull();
    assertThat(tareaService).isNotNull();
    assertThat(vendedorService).isNotNull();
  }
}
