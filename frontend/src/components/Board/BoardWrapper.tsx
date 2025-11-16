import React from 'react';
import { useParams } from 'react-router-dom';
import { Board } from './Board';

export const BoardWrapper: React.FC = () => {
  const { id } = useParams<{ id: string }>();
  const boardId = id ? parseInt(id, 10) : 1;
  return <Board boardId={boardId} />;
};

