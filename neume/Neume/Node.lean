import Neume.Shadowing
open Neumatic
variable {Neume : Type} [Neumatic Neume]

-- 经过节点

/-- 经过节点兜底律 a X 如果兜底,则后面无论换成什么，a 都可以兜底 -/
theorem passing_node_catch_all (a : Neume) (passing : PassingNode a) (X Z: Neume) (catch_all : CatchAll (a * X))
: CatchAll (a * Z) := by
  intro Y
  have eq : a * Z = a * Z 丨 a * X := (passing_node_absorption a passing Z X).symm
  rw [eq, or_associativity (a*Z) (a*X) Y, catch_all]

/-- 经过节点分配率 这里会引用三条基本公理 -/
theorem passing_node_distributivity (a : Neume) (passing : PassingNode a) (X Y Z : Neume) : <a * X 丨 Y> * Z = <a * X * Z 丨 Y * Z> := by
  match Classical.em (CatchAll (a * X)) with
  | Or.inl catch_all => rw[catch_all Y, concatenation_associativity, passing_node_catch_all a passing X (X * Z) catch_all]
  | Or.inr no_catch_all => rw[neume_distributivity (a * X) Y Z (Or.inl no_catch_all)]

-- 截止节点

/-- 截止节点分配律 -/
theorem cutoff_distributivity (Y Z: Neume) : <! 丨 Y> * Z = ! 丨 Y * Z := by
  match Classical.em (CatchAll (! : Neume)) with
  | Or.inl catch_all => rw[catch_all Y, catch_all (Y*Z), cutoff_law]
  | Or.inr no_catch_all => rw[neume_distributivity (!) Y Z (Or.inl no_catch_all), cutoff_law]