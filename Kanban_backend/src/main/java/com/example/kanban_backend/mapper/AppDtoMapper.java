package com.example.kanban_backend.mapper;

import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

import com.example.kanban_backend.domain.Board;
import com.example.kanban_backend.domain.BoardList;
import com.example.kanban_backend.domain.User;
import com.example.kanban_backend.domain.Workspace;
import com.example.kanban_backend.dto.board.BoardListResponse;
import com.example.kanban_backend.dto.board.BoardResponse;
import com.example.kanban_backend.dto.user.UserResponse;
import com.example.kanban_backend.dto.workspace.WorkspaceResponse;

@Mapper(componentModel = "spring")
public interface AppDtoMapper {

    UserResponse toUser(User user);

    @Mapping(target = "ownerUserId", source = "owner.id")
    WorkspaceResponse toWorkspace(Workspace workspace);

    @Mapping(target = "workspaceId", source = "workspace.id")
    BoardResponse toBoard(Board board);

    @Mapping(target = "boardId", source = "board.id")
    BoardListResponse toBoardList(BoardList list);
}
