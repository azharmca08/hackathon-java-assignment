package com.fulfilment.application.monolith.warehouses.adapters.database;

import com.fulfilment.application.monolith.warehouses.domain.models.Warehouse;
import com.fulfilment.application.monolith.warehouses.domain.ports.WarehouseStore;
import io.quarkus.hibernate.orm.panache.PanacheRepository;
import jakarta.enterprise.context.ApplicationScoped;
import java.util.List;
import org.jboss.logging.Logger;

@ApplicationScoped
public class WarehouseRepository implements WarehouseStore, PanacheRepository<DbWarehouse> {

  private static final Logger LOGGER = Logger.getLogger(WarehouseRepository.class.getName());

  @Override
  public List<Warehouse> getAll() {
    List<DbWarehouse> dbList = this.listAll();
    LOGGER.debugf("getAll() - found %d DbWarehouse records", dbList.size());
    return dbList.stream().map(DbWarehouse::toWarehouse).toList();
  }

  @Override
  public void create(Warehouse warehouse) {
    DbWarehouse dbWarehouse = new DbWarehouse();
    dbWarehouse.businessUnitCode = warehouse.businessUnitCode;
    dbWarehouse.location = warehouse.location;
    dbWarehouse.capacity = warehouse.capacity;
    dbWarehouse.stock = warehouse.stock;
    dbWarehouse.createdAt = warehouse.createdAt;
    dbWarehouse.archivedAt = warehouse.archivedAt;

    LOGGER.debugf("create() - persisting warehouse %s (location=%s, capacity=%d, stock=%d)",
        dbWarehouse.businessUnitCode, dbWarehouse.location, dbWarehouse.capacity, dbWarehouse.stock);
    this.persist(dbWarehouse);
    LOGGER.infof("create() - persisted warehouse %s", dbWarehouse.businessUnitCode);
  }

  @Override
  public void update(Warehouse warehouse) {
    LOGGER.debugf("update() - looking up warehouse by businessUnitCode=%s", warehouse.businessUnitCode);
    DbWarehouse dbWarehouse = find("businessUnitCode", warehouse.businessUnitCode).firstResult();
    if (dbWarehouse != null) {
      LOGGER.debugf("update() - before: location=%s capacity=%d stock=%d archivedAt=%s",
          dbWarehouse.location, dbWarehouse.capacity, dbWarehouse.stock, dbWarehouse.archivedAt);

      dbWarehouse.location = warehouse.location;
      dbWarehouse.capacity = warehouse.capacity;
      dbWarehouse.stock = warehouse.stock;
      dbWarehouse.archivedAt = warehouse.archivedAt;

      LOGGER.debugf("update() - after: location=%s capacity=%d stock=%d archivedAt=%s",
          dbWarehouse.location, dbWarehouse.capacity, dbWarehouse.stock, dbWarehouse.archivedAt);

      // This will trigger optimistic locking if version conflicts exist
      getEntityManager().merge(dbWarehouse);
      LOGGER.infof("update() - merged warehouse %s", warehouse.businessUnitCode);
    }
  }

  @Override
  public void remove(Warehouse warehouse) {
    // Find the warehouse by business unit code
    LOGGER.debugf("remove() - looking up warehouse by businessUnitCode=%s", warehouse.businessUnitCode);
    DbWarehouse dbWarehouse = find("businessUnitCode", warehouse.businessUnitCode).firstResult();
    
    // Validation 1: Warehouse must exist
    if (dbWarehouse == null) {
      LOGGER.warnf("remove() - warehouse not found: %s", warehouse.businessUnitCode);
      throw new IllegalArgumentException(
          "Warehouse with business unit code '" + warehouse.businessUnitCode + "' does not exist");
    }
    
    // Validation 2: Warehouse must not already be archived
    if (dbWarehouse.archivedAt != null) {
      LOGGER.warnf("remove() - warehouse already archived: %s", warehouse.businessUnitCode);
      throw new IllegalArgumentException(
          "Warehouse with business unit code '" + warehouse.businessUnitCode + "' is already archived");
    }
    
    // Perform soft-delete by setting archived timestamp
    dbWarehouse.archivedAt = java.time.LocalDateTime.now();
    LOGGER.infof("remove() - archiving warehouse %s at %s", warehouse.businessUnitCode, dbWarehouse.archivedAt);

    // Update the warehouse (this will trigger optimistic locking if version conflicts exist)
    getEntityManager().merge(dbWarehouse);
    LOGGER.debugf("remove() - merged archive for warehouse %s", warehouse.businessUnitCode);
  }

  @Override
  public Warehouse findByBusinessUnitCode(String buCode) {
    LOGGER.debugf("findByBusinessUnitCode() - searching for %s", buCode);
    DbWarehouse dbWarehouse = find("businessUnitCode", buCode).firstResult();
    if (dbWarehouse == null) {
      LOGGER.debugf("findByBusinessUnitCode() - not found: %s", buCode);
      return null;
    }
    LOGGER.debugf("findByBusinessUnitCode() - found: %s (archivedAt=%s, stock=%d)", buCode, dbWarehouse.archivedAt, dbWarehouse.stock);
    return dbWarehouse.toWarehouse();
  }
}
