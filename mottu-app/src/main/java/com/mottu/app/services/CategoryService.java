package com.mottu.app.services;

import com.mottu.app.dtos.requests.CategoryRequest;
import com.mottu.app.dtos.requests.DelayPenaltyRequest;
import com.mottu.app.dtos.responses.CategoryResponse;
import com.mottu.app.entities.Category;
import com.mottu.app.entities.DelayPenalty;
import com.mottu.app.entities.Vehicle;
import com.mottu.app.enums.rent.RentStatus;
import com.mottu.app.exceptions.ResourceCategoryHasActiveVehicleException;
import com.mottu.app.exceptions.ResourceDatabaseException;
import com.mottu.app.exceptions.ResourceExistsException;
import com.mottu.app.exceptions.ResourceNotFoundException;
import com.mottu.app.repositories.CategoryRepository;
import com.mottu.app.repositories.VehicleRepository;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;


@Service
public class CategoryService {

    @Autowired
    private CategoryRepository categoryRepository;

    @Autowired
    private VehicleRepository vehicleRepository;

    /**
     * Cria uma nova categoria no sistema.
     *
     * @param categoryRequest Objeto contendo os dados da categoria a ser criada.
     *                        Deve incluir o nome da categoria e, opcionalmente, uma lista de penalidades por atraso.
     * @return Um objeto `CategoryResponse` representando a categoria criada.
     * @throws ResourceExistsException   Se já existir uma categoria com o mesmo nome.
     * @throws ResourceDatabaseException Se ocorrer um erro ao salvar a categoria no banco de dados.
     */
    public CategoryResponse createCategory(CategoryRequest categoryRequest) throws ResourceExistsException, ResourceDatabaseException {
        Optional<Category> existingCategory = categoryRepository.findByName(categoryRequest.getName());

        if (existingCategory.isPresent()) {
            throw new ResourceExistsException("Categoria já existe!");
        }

        Category category = new Category();
        BeanUtils.copyProperties(categoryRequest, category);
        category.setRegistration(LocalDate.now());

        if (categoryRequest.getDelayPenalties() != null && !categoryRequest.getDelayPenalties().isEmpty()) {
            List<DelayPenalty> penalties = new ArrayList<>();
            for (DelayPenaltyRequest penaltyRequest : categoryRequest.getDelayPenalties()) {
                DelayPenalty penalty = new DelayPenalty();
                penalty.setDays(penaltyRequest.days());
                penalty.setPercentage(penaltyRequest.percentage());
                penalty.setCategory(category);
                penalties.add(penalty);
            }
            category.setDelayPenalties(penalties);
        }
        Category savedCategory = categoryRepository.save(category);
        return new CategoryResponse(savedCategory);

    }

    public List<CategoryResponse> readAllCategories() throws ResourceDatabaseException {
        List<Category> categories = categoryRepository.findAll();
        return categories.stream().map(CategoryResponse::new).collect(Collectors.toList());
    }

    /**
     * Atualiza uma categoria existente no sistema.
     *
     * @param id              O ID da categoria a ser atualizada.
     * @param categoryRequest Objeto contendo os novos dados para atualizar a categoria.
     * @return Um objeto `CategoryResponse` representando a categoria atualizada.
     * @throws ResourceDatabaseException Se ocorrer um erro ao acessar o banco de dados.
     * @throws ResourceExistsException   Se a categoria estiver vinculada a um aluguel em andamento.
     */
    public CategoryResponse updateCategory(Long id, CategoryRequest categoryRequest) throws ResourceDatabaseException, ResourceExistsException {
        try {
            Category categoryUpdate = categoryRepository.findById(id)
                    .orElseThrow(() -> new ResourceNotFoundException("Categoria não encontrada"));

            if (isCategoryLinkedWithUncompletedRent(id)) {
                throw new ResourceExistsException("Categoria com aluguel em andamento não pode ser editada!");
            }

            BeanUtils.copyProperties(categoryRequest, categoryUpdate);
            categoryRepository.save(categoryUpdate);
            return new CategoryResponse(categoryUpdate);

        } catch (ResourceNotFoundException e) {
            throw new ResourceDatabaseException("Erro ao atualizar a categoria no banco de dados");

        }

    }

    /**
     * Exclui uma categoria do sistema com base no ID fornecido.
     *
     * @param id O ID da categoria a ser excluída.
     * @throws ResourceDatabaseException                 Se ocorrer um erro ao acessar o banco de dados.
     * @throws ResourceNotFoundException                 Se a categoria com o ID fornecido não for encontrada.
     * @throws ResourceCategoryHasActiveVehicleException Se a categoria possuir veículos associados.
     */
    public void deleteCategory(long id) throws ResourceDatabaseException {
        try {
            Category category = categoryRepository.findById(id)
                    .orElseThrow(() -> new ResourceNotFoundException(
                            "Sem registros de categoria com o ID: " + id
                    ));

            List<Vehicle> vehicles = vehicleRepository.findByCategoryId(id);
            if (!vehicles.isEmpty()) {
                throw new ResourceCategoryHasActiveVehicleException("Não é possível remover a categoria com ID " + id + " porque ele possui veiculo associado.");
            }

            categoryRepository.delete(category);

        } catch (ResourceNotFoundException e) {
            throw new RuntimeException(e);
        }
    }

    /**
     * Busca uma categoria pelo nome.
     *
     * @param name O nome da categoria a ser buscada.
     * @return A entidade `Category` correspondente ao nome fornecido.
     * @throws ResourceNotFoundException Se nenhuma categoria com o nome fornecido for encontrada.
     */
    public Category findCategoryByName(String name) throws ResourceNotFoundException {
        return categoryRepository.findByName(name)
                .orElseThrow(() -> new ResourceNotFoundException("Categoria não encontrada com o nome: " + name));
    }

    /**
     * Busca uma categoria pelo ID.
     *
     * @param id O ID da categoria a ser buscada.
     * @return Um objeto `CategoryResponse` representando a categoria encontrada.
     * @throws ResourceNotFoundException Se nenhuma categoria com o ID fornecido for encontrada.
     */
    public CategoryResponse findCategoryById(long id) throws ResourceNotFoundException {
        Category category = categoryRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Category não encontrado"));
        return new CategoryResponse(category);
    }

    /**
     * Verifica se uma categoria está vinculada a um aluguel não concluído.
     *
     * @param categoryId O ID da categoria a ser verificada.
     * @return `true` se a categoria estiver vinculada a um aluguel não concluído, caso contrário, `false`.
     */
    public boolean isCategoryLinkedWithUncompletedRent(Long categoryId) {
        return categoryRepository.existsByCategoryIdAndStatusNotCompleted(categoryId, RentStatus.COMPLETED);
    }
}
