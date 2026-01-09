package ec.edu.ups.icc.fundamentos01.products.services;


import ec.edu.ups.icc.fundamentos01.exceptions.domain.BusinessException;
import ec.edu.ups.icc.fundamentos01.exceptions.domain.ConflictException;
import ec.edu.ups.icc.fundamentos01.exceptions.domain.NotFoundException;
import ec.edu.ups.icc.fundamentos01.products.dtos.*;
import ec.edu.ups.icc.fundamentos01.products.entities.Product;
import ec.edu.ups.icc.fundamentos01.products.entities.ProductEntity;
import ec.edu.ups.icc.fundamentos01.products.mappers.ProductMapper;
import ec.edu.ups.icc.fundamentos01.products.repositories.ProductRepository;
import org.springframework.stereotype.Service;
import java.util.List;

@Service
public class ProductServiceImpl implements ProductsService {

    private final ProductRepository repository;

    public ProductServiceImpl(ProductRepository repository) {
        this.repository = repository;
    }
//generar automatico
//@Getters
//@Setters
//@Constructurs
@Override
public ProductResponseDto secureUpdate(int id, SecureUpdateProductDto dto) {
    ProductEntity entity = repository.findById((long) id)
            .orElseThrow(() -> new BusinessException("Producto no encontrado"));

    if (dto.price != null && dto.price > 1000) {
        if (dto.reason == null || dto.reason.isBlank()) {
            throw new BusinessException(
                    "Productos con precio mayor a 1000 requieren justificación"
            );
        }
    }

    Product product = Product.fromEntity(entity);

    if (dto.name != null) product.setName(dto.name);
    if (dto.price != null) product.setPrice(dto.price);
    if (dto.description != null) product.setDescription(dto.description);

    ProductEntity saved = repository.save(product.toEntity());

    return ProductMapper.toResponse(Product.fromEntity(saved));
}
    @Override
    public List<ProductResponseDto> findAll() {
        return repository.findAll().stream()
                .map(Product::fromEntity).map(Product::toResponseDto).toList();
    }

    @Override
    public Object findOne(int id) {
        return repository.findById((long) id)
                .map(Product::fromEntity).map(Product::toResponseDto)
                .orElseThrow(() -> new NotFoundException("Producto no encontrado con ID: " + id));
    }

    @Override
    public ProductResponseDto create(CreateProductDto dto) {
        if (repository.findByName(dto.name).isPresent()) {
            throw new ConflictException("Ya existe un producto con el nombre: " + dto.name);
        }

        Product product = Product.fromDto(dto);
        var savedEntity = repository.save(product.toEntity());
        return Product.fromEntity(savedEntity).toResponseDto();
    }

    @Override
    public Object update(int id, UpdateProductDto dto) {
        return repository.findById((long) id)
                .map(Product::fromEntity)
                .map(p -> p.update(dto))
                .map(Product::toEntity)
                .map(repository::save)
                .map(Product::fromEntity).map(Product::toResponseDto)
                .orElseThrow(() -> new NotFoundException("Producto no encontrado para actualizar"));
    }

    @Override
    public Object partialUpdate(int id, PartialUpdateProductDto dto) {
        return repository.findById((long) id)
                .map(Product::fromEntity)
                .map(p -> p.partialUpdate(dto))
                .map(Product::toEntity)
                .map(repository::save)
                .map(Product::fromEntity).map(Product::toResponseDto)
                .orElseThrow(() -> new NotFoundException("Producto no encontrado para actualizar"));
    }

    @Override
    public Object delete(int id) {
        if (!repository.existsById((long) id)) {
            throw new NotFoundException("No se puede eliminar. Producto no encontrado con ID: " + id);
        }
        repository.deleteById((long) id);
        return "Deleted successfully";
    }

    @Override
    public void validateName(int id, String name) {
        repository.findByName(name).ifPresent(product -> {
            if (product.getId() != id) {
                throw new ConflictException("Ya existe un producto con el nombre: " + name);
            }
        });
    }
}