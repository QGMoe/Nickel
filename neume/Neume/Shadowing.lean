import Neume.Operators
open Neumatic
variable {Neume : Type} [Neumatic Neume]

/-- 幂等律 -/
theorem or_idempotence (X :Neume) : X 丨 X = X := by
  have h : X 丨 # 丨 X * <> = X 丨 # := neume_shadowing X # <>
  rw [bypass_law, skip_law, or_mask] at h
  exact h

/-- 令谱吸收律 -/
theorem neume_absorption (X Z : Neume) : X 丨 X * Z = X := by
  have h : X 丨 # 丨 X * Z = X 丨 # := neume_shadowing X # Z
  rw [bypass_law, or_mask] at h
  exact h

/-- 经过节点吸收律 -/
theorem passing_node_absorption (a :Neume) (passing : PassingNode a) (X Z : Neume) : a * X 丨 a * Z = a * X := by
  have h : a * X 丨 # 丨 a * Z = a * X 丨 # := passing_node_shadowing a X # Z passing
  rw [bypass_law, or_mask] at h
  exact h

/-- 重复遮蔽律 -/
theorem duplicate_shadowing (X Y: Neume) : X 丨 Y 丨 X = X 丨 Y := by
  have h : X 丨 Y 丨 X * <> = X 丨 Y := neume_shadowing X Y <>
  rw [skip_law] at h
  exact h