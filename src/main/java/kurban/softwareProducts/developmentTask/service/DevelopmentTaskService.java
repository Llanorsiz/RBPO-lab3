package kurban.softwareProducts.developmentTask.service;

import kurban.softwareProducts.common.error.BadRequestException;
import kurban.softwareProducts.common.error.ConflictException;
import kurban.softwareProducts.common.error.NotFoundException;
import kurban.softwareProducts.developmentTask.exception.DevelopmentTaskNotFoundException;
import kurban.softwareProducts.developmentTask.mapper.DevelopmentTaskMapper;
import kurban.softwareProducts.developmentTask.model.DevelopmentTask;
import kurban.softwareProducts.developmentTask.model.DevelopmentTaskProgress;
import kurban.softwareProducts.developmentTask.repository.DevelopmentTaskRepository;
import kurban.softwareProducts.developmentTask.web.request.CreateDevelopmentTaskRequest;
import kurban.softwareProducts.developmentTask.web.request.UpdateDevelopmentTaskRequest;
import kurban.softwareProducts.developmentTask.web.response.DevelopmentTaskResponse;
import kurban.softwareProducts.release.exception.ReleaseNotFoundException;
import kurban.softwareProducts.release.model.Release;
import kurban.softwareProducts.release.model.ReleaseStatus;
import kurban.softwareProducts.release.repository.ReleaseRepository;
import kurban.softwareProducts.softwareProduct.exception.SoftwareProductNotFoundException;
import kurban.softwareProducts.softwareProduct.repository.SoftwareProductRepository;
import kurban.softwareProducts.user.exception.UserNotFoundException;
import kurban.softwareProducts.user.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class DevelopmentTaskService {
    private final DevelopmentTaskMapper developmentTaskMapper;
    private final UserRepository userRepository;

    private final DevelopmentTaskRepository developmentTaskRepository;
    private final SoftwareProductRepository softwareProductRepository;
    private final ReleaseRepository releaseRepository;

    public List<DevelopmentTaskResponse> getDevelopmentTasks() {
        return developmentTaskRepository.findAll()
                .stream()
                .map(developmentTaskMapper::toDevelopmentTaskResponse)
                .toList();
    }

    public DevelopmentTaskResponse getDevelopmentTask(Long developmentTaskId){
        return developmentTaskRepository.findById(developmentTaskId)
                .map(developmentTaskMapper::toDevelopmentTaskResponse)
                .orElseThrow(DevelopmentTaskNotFoundException::new);
    }

    @Transactional
    public DevelopmentTaskResponse completeTask(Long taskId){
        DevelopmentTask developmentTask = developmentTaskRepository.findById(taskId)
                .orElseThrow(() -> new NotFoundException("Задача не найдена"));

        if(developmentTask.getProgress() != DevelopmentTaskProgress.IN_PROGRESS){
            throw new ConflictException("Завершить задачу можно, когда она в процессе");
        }

        developmentTask.setProgress(DevelopmentTaskProgress.DONE);
        return developmentTaskMapper.toDevelopmentTaskResponse(developmentTask);
    }

    @Transactional
    public DevelopmentTaskResponse assignTask(Long taskId, Long userId){
        DevelopmentTask developmentTask = developmentTaskRepository.findById(taskId)
                .orElseThrow(() -> new NotFoundException("Задача не найдена"));
        if(developmentTask.getProgress() == DevelopmentTaskProgress.DONE){
            throw new ConflictException("Нельзя назначить исполнителя уже на выполненную задачу");
        }

        if(!userRepository.existsById(userId)){
            throw new NotFoundException("Пользователь не найден");
        }

        developmentTask.setAssigneeUserId(userId);
        return developmentTaskMapper.toDevelopmentTaskResponse(developmentTask);
    }

    @Transactional
    public DevelopmentTaskResponse moveToRelease(Long taskId, Long releaseId) {
        DevelopmentTask task = developmentTaskRepository.findById(taskId)
                .orElseThrow(DevelopmentTaskNotFoundException::new);
        Release release = releaseRepository.findById(releaseId)
                .orElseThrow(ReleaseNotFoundException::new);

        if (task.getProgress() == DevelopmentTaskProgress.DONE) {
            throw new ConflictException("Нельзя перенести выполненную задачу");
        }
        if (!release.getProductId().equals(task.getProductId())) {
            throw new ConflictException("Релиз относится к другому продукту");
        }
        if (release.getStatus() == ReleaseStatus.DEPRECATED) {
            throw new ConflictException("Нельзя перенести задачу в устаревший релиз");
        }
        if (releaseId.equals(task.getReleaseId())) {
            throw new BadRequestException("Задача уже находится в этом релизе");
        }

        task.setReleaseId(releaseId);
        return developmentTaskMapper.toDevelopmentTaskResponse(task);
    }

    @Transactional
    public DevelopmentTaskResponse createDevelopmentTask(CreateDevelopmentTaskRequest request) {

        if (!userRepository.existsById(request.getAssigneeUserId())) {
            throw new UserNotFoundException();
        }

        if (!softwareProductRepository.existsById(request.getProductId())) {
            throw new SoftwareProductNotFoundException();
        }

        if (!releaseRepository.existsById(request.getReleaseId())) {
            throw new ReleaseNotFoundException();
        }

        DevelopmentTask developmentTask = developmentTaskMapper.fromCreateDevelopmentTaskRequest(request);
        developmentTaskRepository.save(developmentTask);
        return developmentTaskMapper.toDevelopmentTaskResponse(developmentTask);
    }

    @Transactional
    public DevelopmentTaskResponse updateDevelopmentTask(Long developmentTaskId, UpdateDevelopmentTaskRequest request) {
        DevelopmentTask developmentTask = developmentTaskRepository.findById(developmentTaskId)
                .orElseThrow(DevelopmentTaskNotFoundException::new);
        developmentTaskMapper.updateFromUpdateDevelopmentTaskRequest(request, developmentTask);
        return developmentTaskMapper.toDevelopmentTaskResponse(developmentTask);
    }

    @Transactional
    public void deleteDevelopmentTask(Long developmentTaskId) {
        developmentTaskRepository.deleteById(developmentTaskId);
    }
}